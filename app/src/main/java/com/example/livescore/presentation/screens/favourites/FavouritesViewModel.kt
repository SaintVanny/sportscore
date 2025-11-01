package com.example.livescore.presentation.screens.favourites

import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.livescore.domain.use_cases.GetAllFavouritePlayersUseCase
import com.example.livescore.domain.use_cases.GetAllFavouriteTeamsUseCase
import com.example.livescore.domain.use_cases.GetAllFavouriteTournamentsUseCase
import com.example.livescore.domain.use_cases.GetFavouriteMatchesUseCase
import com.example.livescore.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

/**
 * Типы табов для экрана Favourites
 */
enum class FavouriteTab {
//    TOURNAMENTS,
    PLAYERS,
    TEAMS
}

/**
 * ViewModel для экрана Favourites
 *
 * Управляет тремя типами избранного (Tournaments, Teams, Players)
 * и отображением матчей, связанных с избранными элементами
 *
 * Реактивно обновляет UI при изменениях в БД благодаря Flow
 */
@HiltViewModel
class FavouritesViewModel @Inject constructor(
    private val getAllFavouriteTournamentsUseCase: GetAllFavouriteTournamentsUseCase,
    private val getAllFavouriteTeamsUseCase: GetAllFavouriteTeamsUseCase,
    private val getAllFavouritePlayersUseCase: GetAllFavouritePlayersUseCase,
    private val getFavouriteMatchesUseCase: GetFavouriteMatchesUseCase
) : ViewModel() {

    companion object {
        private const val TAG = "FavouritesViewModel"
    }

//    private val _selectedTab = mutableStateOf(FavouriteTab.TOURNAMENTS)
    private val _selectedTab = mutableStateOf(FavouriteTab.PLAYERS)
    val selectedTab: State<FavouriteTab> = _selectedTab

    private val _screenState = mutableStateOf(FavouritesScreenState())
    val screenState: State<FavouritesScreenState> = _screenState

    init {
        Log.d(TAG, "ViewModel initialized")
        // Загружаем данные для первого таба по умолчанию
//        loadFavouritesForTab(FavouriteTab.TOURNAMENTS)
        loadFavouritesForTab(FavouriteTab.PLAYERS)
    }

    /**
     * Обработка выбора таба пользователем
     * Загружает соответствующие данные
     */
    fun onTabSelected(tab: FavouriteTab) {
        Log.d(TAG, "onTabSelected() called with tab: $tab")
        _selectedTab.value = tab
        loadFavouritesForTab(tab)
    }

    /**
     * Загрузка данных для выбранного таба
     * - Загружает список избранных элементов
     * - Загружает отфильтрованные матчи
     */
    private fun loadFavouritesForTab(tab: FavouriteTab) {
        Log.d(TAG, "loadFavouritesForTab() called with tab: $tab")
        when (tab) {
//            FavouriteTab.TOURNAMENTS -> loadTournaments()
            FavouriteTab.TEAMS -> loadTeams()
            FavouriteTab.PLAYERS -> loadPlayers()
        }

        // Загружаем матчи для выбранного типа избранного
        loadFavouriteMatches(tab)
    }

    /**
     * Загрузка избранных турниров из БД
     * Подписывается на Flow для автоматического обновления
     */
    private fun loadTournaments() {
        Log.d(TAG, "loadTournaments() called")
        getAllFavouriteTournamentsUseCase().onEach { tournaments ->
            Log.d(TAG, "Received ${tournaments.size} favourite tournaments")
            _screenState.value = _screenState.value.copy(
                favouriteTournaments = tournaments,
                isLoading = false
            )
        }.launchIn(viewModelScope)
    }

    /**
     * Загрузка избранных команд из БД
     * Подписывается на Flow для автоматического обновления
     */
    private fun loadTeams() {
        Log.d(TAG, "loadTeams() called")
        getAllFavouriteTeamsUseCase().onEach { teams ->
            Log.d(TAG, "Received ${teams.size} favourite teams")
            _screenState.value = _screenState.value.copy(
                favouriteTeams = teams,
                isLoading = false
            )
        }.launchIn(viewModelScope)
    }

    /**
     * Загрузка избранных игроков из БД
     * Подписывается на Flow для автоматического обновления
     */
    private fun loadPlayers() {
        Log.d(TAG, "loadPlayers() called")
        getAllFavouritePlayersUseCase().onEach { players ->
            Log.d(TAG, "Received ${players.size} favourite players")
            _screenState.value = _screenState.value.copy(
                favouritePlayers = players,
                isLoading = false
            )
        }.launchIn(viewModelScope)
    }

    /**
     * Загрузка матчей, связанных с избранными элементами
     *
     * Use Case внутри комбинирует два Flow (матчи + избранные)
     * и фильтрует матчи по правилам для каждого типа таба
     *
     * @param tab - тип избранного для фильтрации матчей
     */
    private fun loadFavouriteMatches(tab: FavouriteTab) {
        Log.d(TAG, "loadFavouriteMatches() called with tab: $tab")
        getFavouriteMatchesUseCase(tab).onEach { resource ->
            when (resource) {
                is Resource.Success -> {
                    Log.d(TAG, "Matches loaded successfully: ${resource.data?.size ?: 0} matches")
                    _screenState.value = _screenState.value.copy(
                        favouriteMatches = resource.data ?: emptyList(),
                        isMatchesLoading = false,
                        matchesError = ""
                    )
                }
                is Resource.Error -> {
                    Log.e(TAG, "Error loading matches: ${resource.message}")
                    _screenState.value = _screenState.value.copy(
                        favouriteMatches = emptyList(),
                        isMatchesLoading = false,
                        matchesError = resource.message ?: "Ошибка загрузки матчей"
                    )
                }
                is Resource.Loading -> {
                    Log.d(TAG, "Loading matches...")
                    _screenState.value = _screenState.value.copy(
                        isMatchesLoading = true,
                        matchesError = ""
                    )
                }
            }
        }.launchIn(viewModelScope)
    }
}
