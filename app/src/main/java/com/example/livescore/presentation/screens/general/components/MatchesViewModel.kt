package com.example.livescore.presentation.screens.general.components

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.livescore.domain.models.SportType
import com.example.livescore.domain.use_cases.GetMatchesUseCase
import com.example.livescore.presentation.screens.general.MatchesListState
import com.example.livescore.util.MockSportsData
import com.example.livescore.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

/**
 * ViewModel для экрана списка матчей
 *
 * Управляет загрузкой данных матчей для различных видов спорта:
 * - Soccer: реальные данные через API (GetMatchesUseCase)
 * - Basketball: реальные данные через API (MatchesRepository.getBasketballMatches)
 * - Hockey: реальные данные через API (MatchesRepository.getHockeyMatches)
 * - MMA: реальные данные через API (MatchesRepository.getMmaMatches)
 * - Volleyball: реальные данные через API (MatchesRepository.getVolleyballMatches)
 */
@HiltViewModel
class MatchesViewModel @Inject constructor(
    private val getMatchesUseCase: GetMatchesUseCase,
    private val repository: com.example.livescore.domain.repository.MatchesRepository
) : ViewModel() {

    private val _state = mutableStateOf(MatchesListState())
    val state: State<MatchesListState> = _state

    init {
        // По умолчанию загружаем Soccer
        loadMatches(SportType.SOCCER)
    }

    /**
     * Обработка выбора вида спорта пользователем
     *
     * Проверяет, не выбран ли уже этот вид спорта (оптимизация),
     * и загружает соответствующие данные матчей
     *
     * @param sportType - выбранный пользователем вид спорта
     */
    fun onSportSelected(sportType: SportType) {
        // Оптимизация: не перезагружаем, если уже выбран этот вид спорта
        if (_state.value.selectedSport == sportType) {
            return
        }
        loadMatches(sportType)
    }

    /**
     * Маршрутизация загрузки данных в зависимости от вида спорта
     *
     * Soccer - через реальный API (API-Football)
     * Basketball - через реальный API (API-Basketball)
     * Hockey - через реальный API (API-Hockey)
     * MMA - через реальный API (API-MMA)
     * Volleyball - через реальный API (API-Volleyball)
     *
     * @param sportType - вид спорта для загрузки
     */
    private fun loadMatches(sportType: SportType) {
        when (sportType) {
            SportType.SOCCER -> {
                // Загрузка реальных данных через UseCase и API
                loadSoccerMatches(sportType)
            }
            SportType.BASKETBALL -> {
                // Загрузка реальных данных Basketball через API
                loadBasketballMatches(sportType)
            }
            SportType.HOCKEY -> {
                // Загрузка реальных данных Hockey через API
                loadHockeyMatches(sportType)
            }
            SportType.BASEBALL -> {
                // Загрузка реальных данных Baseball через API
                loadBaseballMatches(sportType)
            }
            SportType.VOLLEYBALL -> {
                // Загрузка реальных данных Volleyball через API
                loadVolleyballMatches(sportType)
            }
        }
    }

    /**
     * Загрузка реальных данных Soccer через API
     *
     * Использует существующий GetMatchesUseCase для получения данных
     * из Sports API с полным циклом состояний (Loading -> Success/Error)
     *
     * @param sportType - тип спорта (SOCCER)
     */
    private fun loadSoccerMatches(sportType: SportType) {
        getMatchesUseCase().onEach { result ->
            when (result) {
                is Resource.Success -> {
                    _state.value = MatchesListState(
                        matches = result.data ?: emptyList(),
                        selectedSport = sportType,
                        isLoading = false
                    )
                }
                is Resource.Error -> {
                    _state.value = MatchesListState(
                        error = result.message ?: "An unexpected error occurred",
                        selectedSport = sportType,
                        isLoading = false
                    )
                }
                is Resource.Loading -> {
                    _state.value = MatchesListState(
                        isLoading = true,
                        selectedSport = sportType
                    )
                }
            }
        }.launchIn(viewModelScope)
    }

    /**
     * Загрузка реальных данных Basketball через API
     *
     * Использует repository.getBasketballMatches() для получения данных
     * из API-Basketball v1 с полным циклом состояний (Loading -> Success/Error)
     *
     * @param sportType - тип спорта (BASKETBALL)
     */
    private fun loadBasketballMatches(sportType: SportType) {
        repository.getBasketballMatches().onEach { result ->
            when (result) {
                is Resource.Success -> {
                    _state.value = MatchesListState(
                        matches = result.data ?: emptyList(),
                        selectedSport = sportType,
                        isLoading = false
                    )
                }
                is Resource.Error -> {
                    _state.value = MatchesListState(
                        error = result.message ?: "An unexpected error occurred",
                        selectedSport = sportType,
                        isLoading = false
                    )
                }
                is Resource.Loading -> {
                    _state.value = MatchesListState(
                        isLoading = true,
                        selectedSport = sportType
                    )
                }
            }
        }.launchIn(viewModelScope)
    }

    /**
     * Загрузка реальных данных Hockey через API
     *
     * Использует repository.getHockeyMatches() для получения данных
     * из API-Hockey v1 с полным циклом состояний (Loading -> Success/Error)
     *
     * @param sportType - тип спорта (HOCKEY)
     */
    private fun loadHockeyMatches(sportType: SportType) {
        repository.getHockeyMatches().onEach { result ->
            when (result) {
                is Resource.Success -> {
                    _state.value = MatchesListState(
                        matches = result.data ?: emptyList(),
                        selectedSport = sportType,
                        isLoading = false
                    )
                }
                is Resource.Error -> {
                    _state.value = MatchesListState(
                        error = result.message ?: "An unexpected error occurred",
                        selectedSport = sportType,
                        isLoading = false
                    )
                }
                is Resource.Loading -> {
                    _state.value = MatchesListState(
                        isLoading = true,
                        selectedSport = sportType
                    )
                }
            }
        }.launchIn(viewModelScope)
    }

    /**
     * Загрузка реальных данных Baseball через API
     *
     * Использует repository.getBaseballMatches() для получения данных
     * из API-Baseball v1.0.9 с полным циклом состояний (Loading -> Success/Error)
     *
     * @param sportType - тип спорта (BASEBALL)
     */
    private fun loadBaseballMatches(sportType: SportType) {
        repository.getBaseballMatches().onEach { result ->
            when (result) {
                is Resource.Success -> {
                    _state.value = MatchesListState(
                        matches = result.data ?: emptyList(),
                        selectedSport = sportType,
                        isLoading = false
                    )
                }
                is Resource.Error -> {
                    _state.value = MatchesListState(
                        error = result.message ?: "An unexpected error occurred",
                        selectedSport = sportType,
                        isLoading = false
                    )
                }
                is Resource.Loading -> {
                    _state.value = MatchesListState(
                        isLoading = true,
                        selectedSport = sportType
                    )
                }
            }
        }.launchIn(viewModelScope)
    }

    /**
     * Загрузка реальных данных Volleyball через API
     *
     * Использует repository.getVolleyballMatches() для получения данных
     * из API-Volleyball v1.0.1 с полным циклом состояний (Loading -> Success/Error)
     *
     * @param sportType - тип спорта (VOLLEYBALL)
     */
    private fun loadVolleyballMatches(sportType: SportType) {
        repository.getVolleyballMatches().onEach { result ->
            when (result) {
                is Resource.Success -> {
                    _state.value = MatchesListState(
                        matches = result.data ?: emptyList(),
                        selectedSport = sportType,
                        isLoading = false
                    )
                }
                is Resource.Error -> {
                    _state.value = MatchesListState(
                        error = result.message ?: "An unexpected error occurred",
                        selectedSport = sportType,
                        isLoading = false
                    )
                }
                is Resource.Loading -> {
                    _state.value = MatchesListState(
                        isLoading = true,
                        selectedSport = sportType
                    )
                }
            }
        }.launchIn(viewModelScope)
    }

    /**
     * Legacy метод для обратной совместимости
     *
     * Используется для обновления Soccer данных по требованию
     * (например, pull-to-refresh или retry after error)
     */
    fun getAllMatches() {
        loadMatches(SportType.SOCCER)
    }
}
