package com.example.livescore.presentation.screens.matchdetails

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.livescore.domain.models.FavouriteEntity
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

@HiltViewModel
class MatchDetailsViewModel @Inject constructor(
    private val getMatchDetailsUseCase: GetMatchDetailsUseCase,
    private val oddsUseCase: GetOddsUseCase,
    private val addToFavouritesUseCase: AddToFavouritesUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val _state = mutableStateOf(MatchDetailsState())
    val state: State<MatchDetailsState> = _state

    private var liveUpdateJob: Job? = null
    private var currentMatchId: String? = null

    // === Состояние для диалога добавления в избранное ===

    private val _showFavouritesDialog = mutableStateOf(false)
    val showFavouritesDialog: State<Boolean> = _showFavouritesDialog

    private val _selectedEntity = mutableStateOf<FavouriteEntity?>(null)
    val selectedEntity: State<FavouriteEntity?> = _selectedEntity

    init {
        savedStateHandle.get<String>(Constants.PARAM_MATCH_ID)?.let { match ->
            currentMatchId = match
            getMatchDetails(match)
        }
    }

    /**
     * Загружает детали матча по ID
     * Автоматически запускает live-обновления для матчей в процессе
     */
    private fun getMatchDetails(id: String) {
        getMatchDetailsUseCase(id).onEach { result ->
            when (result) {
                is Resource.Success -> {
                    _state.value = MatchDetailsState(matchdetails = result.data)

                    // Запускаем live-обновления для матчей в процессе
                    result.data?.let { match ->
                        if (isMatchLive(match.status_code)) {
                            startLiveUpdates(id)
                        } else {
                            stopLiveUpdates()
                        }
                    }
                }
                is Resource.Error -> {
                    _state.value = MatchDetailsState(
                        error = result.message ?: "An unexpected error occured"
                    )
                    stopLiveUpdates()
                }
                is Resource.Loading -> {
                    _state.value = MatchDetailsState(isLoading = true)
                }
            }
        }.launchIn(viewModelScope)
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
     * status_code: 1 = первый тайм, 2 = второй тайм
     */
    private fun isMatchLive(statusCode: Int?): Boolean {
        return statusCode == 1 || statusCode == 2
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
