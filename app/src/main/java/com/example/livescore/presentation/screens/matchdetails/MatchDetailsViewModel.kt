package com.example.livescore.presentation.screens.matchdetails

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.livescore.domain.models.FavouriteEntity
import com.example.livescore.domain.models.SportType
import com.example.livescore.domain.use_cases.AddToFavouritesUseCase
import com.example.livescore.domain.use_cases.GetMatchDetailsUseCase
import com.example.livescore.domain.use_cases.GetOddsUseCase
import com.example.livescore.util.Constants
import com.example.livescore.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel для экрана детальной информации о матче
 *
 * Управляет:
 * - Загрузкой детальных данных матча (с учётом типа спорта)
 * - Live-обновлениями для матчей в процессе
 * - Добавлением в избранное (команды, игроки, турниры)
 *
 * Поддерживает два режима работы:
 * 1. Старый API (для обратной совместимости)
 * 2. Новый API с учётом типа спорта (для Soccer использует API-Football v3)
 */
@HiltViewModel
class MatchDetailsViewModel @Inject constructor(
    private val getMatchDetailsUseCase: GetMatchDetailsUseCase,
    private val oddsUseCase: GetOddsUseCase,
    private val addToFavouritesUseCase: AddToFavouritesUseCase,
    private val getVolleyballH2HUseCase: com.example.livescore.domain.use_cases.GetVolleyballH2HUseCase,
    private val getVolleyballStandingsUseCase: com.example.livescore.domain.use_cases.GetVolleyballStandingsUseCase,
    private val getVolleyballTeamStatsUseCase: com.example.livescore.domain.use_cases.GetVolleyballTeamStatsUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val _state = mutableStateOf(MatchDetailsState())
    val state: State<MatchDetailsState> = _state

    private var liveUpdateJob: Job? = null
    private var currentMatchId: String? = null
    private var currentSportType: SportType = SportType.SOCCER // По умолчанию Soccer

    // === Состояние для диалога добавления в избранное ===

    private val _showFavouritesDialog = mutableStateOf(false)
    val showFavouritesDialog: State<Boolean> = _showFavouritesDialog

    private val _selectedEntity = mutableStateOf<FavouriteEntity?>(null)
    val selectedEntity: State<FavouriteEntity?> = _selectedEntity

    init {
        // Получаем ID матча из navigation arguments
        savedStateHandle.get<String>(Constants.PARAM_MATCH_ID)?.let { match ->
            currentMatchId = match

            // Получаем тип спорта из navigation arguments
            savedStateHandle.get<String>(Constants.PARAM_SPORT_TYPE)?.let { sportTypeString ->
                try {
                    // Преобразуем строку в SportType enum
                    currentSportType = SportType.valueOf(sportTypeString)
                } catch (e: IllegalArgumentException) {
                    // Если не удалось распарсить, используем дефолтное значение SOCCER
                    currentSportType = SportType.SOCCER
                }
            }

            // Загружаем детали матча с правильным типом спорта
            getMatchDetails(match)
        }
    }

    /**
     * Загружает детали матча по ID с учётом типа спорта
     *
     * Использует новый API с поддержкой различных источников данных:
     * - SOCCER: API-Football v3 с детальной статистикой, событиями и составами
     * - Другие виды спорта: старый API
     *
     * Автоматически запускает live-обновления для матчей в процессе
     */
    private fun getMatchDetails(id: String) {
        // Используем новый метод с учётом типа спорта
        getMatchDetailsUseCase(id, currentSportType).onEach { result ->
            when (result) {
                is Resource.Success -> {
                    _state.value = MatchDetailsState(
                        matchdetails = result.data,
                        sportType = currentSportType  // Передаём тип спорта в State для UI
                    )

                    // Запускаем live-обновления для матчей в процессе
                    result.data?.let { match ->
                        if (isMatchLive(match.status_code)) {
                            startLiveUpdates(id)
                        } else {
                            stopLiveUpdates()
                        }

                        // Для volleyball автоматически загружаем дополнительные данные
                        if (currentSportType == SportType.VOLLEYBALL) {
                            loadVolleyballData(match)
                        }
                    }
                }
                is Resource.Error -> {
                    _state.value = MatchDetailsState(
                        error = result.message ?: "An unexpected error occured",
                        sportType = currentSportType  // Сохраняем тип спорта даже при ошибке
                    )
                    stopLiveUpdates()
                }
                is Resource.Loading -> {
                    _state.value = MatchDetailsState(
                        isLoading = true,
                        sportType = currentSportType  // Показываем тип спорта во время загрузки
                    )
                }
            }
        }.launchIn(viewModelScope)
    }

    /**
     * Публичный метод для установки типа спорта
     *
     * Используется когда нужно явно указать тип спорта для матча
     * (например, при переходе с главного экрана с выбранным спортом)
     *
     * @param sportType Тип спорта для матча
     */
    fun setSportType(sportType: SportType) {
        currentSportType = sportType
    }

    /**
     * Запускает периодическое обновление данных матча
     * Обновление происходит каждые 60 секунд для live-матчей
     */
    private fun startLiveUpdates(matchId: String) {
        // Останавливаем предыдущие обновления, если они были
        stopLiveUpdates()

        liveUpdateJob = viewModelScope.launch {
            while (true) {
                delay(60000) // 60 секунд

                // Проверяем, что матч все еще идет
                val currentMatch = _state.value.matchdetails
                if (currentMatch != null && isMatchLive(currentMatch.status_code)) {
                    getMatchDetails(matchId)
                } else {
                    // Матч завершился, останавливаем обновления
                    break
                }
            }
        }
    }

    /**
     * Останавливает live-обновления
     */
    private fun stopLiveUpdates() {
        liveUpdateJob?.cancel()
        liveUpdateJob = null
    }

    /**
     * Проверяет, идет ли матч в данный момент
     *
     * Для Soccer/Football:
     * - status_code: 1 = первый тайм, 2 = второй тайм
     *
     * Для Baseball:
     * - status_code: 1 = live (любой иннинг IN1-IN9)
     * - В Baseball все live иннинги мапятся в status_code = 1
     *
     * @param statusCode Код статуса матча
     * @return true если матч идёт в данный момент
     */
    private fun isMatchLive(statusCode: Int?): Boolean {
        return when (currentSportType) {
            SportType.SOCCER -> statusCode == 1 || statusCode == 2  // 1st/2nd half
            SportType.BASEBALL -> statusCode == 1  // IN1-IN9 (все иннинги = 1)
            SportType.BASKETBALL -> statusCode == 1 || statusCode == 2  // Quarters/Halves
            SportType.HOCKEY -> statusCode == 1 || statusCode == 2  // Periods
            SportType.VOLLEYBALL -> statusCode == 1  // Sets in progress
        }
    }

    private fun getOdds(id: String) {
        oddsUseCase(id).onEach { result ->
            when (result) {
                is Resource.Success -> {
                    _state.value = MatchDetailsState(odds = result.data)
                }
                is Resource.Error -> {
                    _state.value = MatchDetailsState(
                        error = result.message ?: "An unexpected error occured"
                    )
                }
                is Resource.Loading -> {
                    _state.value = MatchDetailsState(isLoading = true)
                }
            }
        }.launchIn(viewModelScope)
    }

    /**
     * Очистка ресурсов при уничтожении ViewModel
     */
    override fun onCleared() {
        super.onCleared()
        stopLiveUpdates()
    }

    // === Методы для загрузки volleyball-специфичных данных ===

    /**
     * Загрузить все volleyball-специфичные данные (H2H, Standings, Team Stats)
     *
     * Вызывается автоматически при загрузке деталей volleyball матча
     */
    private fun loadVolleyballData(match: com.example.livescore.domain.models.MatchDetailsModel) {
        val homeTeamId = match.home_team?.team_id
        val awayTeamId = match.away_team?.team_id
        val leagueId = match.league_id
        val season = match.season_id?.toString() ?: java.util.Calendar.getInstance().get(java.util.Calendar.YEAR).toString()

        // Загружаем H2H если есть оба team ID
        if (homeTeamId != null && awayTeamId != null) {
            loadVolleyballH2H(homeTeamId, awayTeamId)
        }

        // Загружаем Standings если есть league ID
        if (leagueId != null) {
            loadVolleyballStandings(leagueId, season)
        }

        // Загружаем статистику домашней команды если есть данные
        if (leagueId != null && homeTeamId != null) {
            loadVolleyballTeamStats(leagueId, season, homeTeamId)
        }
    }

    /**
     * Загрузить историю личных встреч двух команд
     */
    private fun loadVolleyballH2H(teamId1: Int, teamId2: Int) {
        getVolleyballH2HUseCase(teamId1, teamId2).onEach { result ->
            when (result) {
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        volleyballH2H = result.data,
                        volleyballH2HLoading = false,
                        volleyballH2HError = ""
                    )
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(
                        volleyballH2H = null,
                        volleyballH2HLoading = false,
                        volleyballH2HError = result.message ?: "Error loading H2H"
                    )
                }
                is Resource.Loading -> {
                    _state.value = _state.value.copy(
                        volleyballH2HLoading = true,
                        volleyballH2HError = ""
                    )
                }
            }
        }.launchIn(viewModelScope)
    }

    /**
     * Загрузить турнирную таблицу
     */
    private fun loadVolleyballStandings(leagueId: Int, season: String) {
        getVolleyballStandingsUseCase(leagueId, season).onEach { result ->
            when (result) {
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        volleyballStandings = result.data,
                        volleyballStandingsLoading = false,
                        volleyballStandingsError = ""
                    )
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(
                        volleyballStandings = null,
                        volleyballStandingsLoading = false,
                        volleyballStandingsError = result.message ?: "Error loading standings"
                    )
                }
                is Resource.Loading -> {
                    _state.value = _state.value.copy(
                        volleyballStandingsLoading = true,
                        volleyballStandingsError = ""
                    )
                }
            }
        }.launchIn(viewModelScope)
    }

    /**
     * Загрузить статистику команды
     */
    private fun loadVolleyballTeamStats(leagueId: Int, season: String, teamId: Int) {
        getVolleyballTeamStatsUseCase(leagueId, season, teamId).onEach { result ->
            when (result) {
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        volleyballTeamStats = result.data,
                        volleyballTeamStatsLoading = false,
                        volleyballTeamStatsError = ""
                    )
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(
                        volleyballTeamStats = null,
                        volleyballTeamStatsLoading = false,
                        volleyballTeamStatsError = result.message ?: "Error loading team stats"
                    )
                }
                is Resource.Loading -> {
                    _state.value = _state.value.copy(
                        volleyballTeamStatsLoading = true,
                        volleyballTeamStatsError = ""
                    )
                }
            }
        }.launchIn(viewModelScope)
    }

    // === Методы для работы с избранным ===

    /**
     * Обработать клик по имени сущности (команда/игрок/турнир)
     * Показывает диалог подтверждения добавления в избранное
     */
    fun onEntityNameClick(entity: FavouriteEntity) {
        _selectedEntity.value = entity
        _showFavouritesDialog.value = true
    }

    /**
     * Добавить выбранную сущность в избранное
     */
    fun addToFavourites() {
        viewModelScope.launch {
            _selectedEntity.value?.let { entity ->
                try {
                    addToFavouritesUseCase(entity)
                } catch (e: Exception) {
                    // Логируем ошибку, но не показываем пользователю
                    // В продакшене здесь можно добавить Toast или Snackbar
                }
            }
        }
    }

    /**
     * Закрыть диалог добавления в избранное
     */
    fun dismissDialog() {
        _showFavouritesDialog.value = false
        _selectedEntity.value = null
    }
}
