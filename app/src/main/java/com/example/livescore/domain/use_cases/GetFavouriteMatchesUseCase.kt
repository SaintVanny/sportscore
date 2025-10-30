package com.example.livescore.domain.use_cases

import android.util.Log
import com.example.livescore.domain.models.DataModel
import com.example.livescore.domain.repository.FavouritesRepository
import com.example.livescore.domain.repository.MatchesRepository
import com.example.livescore.presentation.screens.favourites.FavouriteTab
import com.example.livescore.util.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

/**
 * Use Case для получения матчей, связанных с избранными элементами
 *
 * Комбинирует данные о матчах и избранных элементах, фильтрует матчи
 * по правилам в зависимости от типа выбранного таба
 *
 * Правила фильтрации:
 * - TOURNAMENTS: матчи где league_id есть в избранных турнирах
 * - TEAMS: матчи где home_team_id или away_team_id есть в избранных командах
 * - PLAYERS: пока не реализовано (требует парсинг lineups)
 */
class GetFavouriteMatchesUseCase @Inject constructor(
    private val matchesRepository: MatchesRepository,
    private val favouritesRepository: FavouritesRepository
) {
    companion object {
        private const val TAG = "FavouriteMatchesUseCase"
    }
    /**
     * Получить отфильтрованные матчи для выбранного таба
     *
     * @param tab - тип избранного (TOURNAMENTS, TEAMS, PLAYERS)
     * @return Flow<Resource<List<DataModel>>> - поток отфильтрованных матчей
     */
    operator fun invoke(tab: FavouriteTab): Flow<Resource<List<DataModel>>> {
        Log.d(TAG, "invoke() called with tab: $tab")
        return when (tab) {
            FavouriteTab.TOURNAMENTS -> getMatchesForFavouriteTournaments()
            FavouriteTab.TEAMS -> getMatchesForFavouriteTeams()
            FavouriteTab.PLAYERS -> getMatchesForFavouritePlayers()
        }
    }

    /**
     * Фильтрация матчей по избранным турнирам
     * Матч попадает в список если match.league_id есть в списке избранных турниров
     */
    private fun getMatchesForFavouriteTournaments(): Flow<Resource<List<DataModel>>> {
        Log.d(TAG, "getMatchesForFavouriteTournaments() called")
        return combine(
            matchesRepository.getMatches(),
            favouritesRepository.getAllFavouriteTournaments()
        ) { matchesResource, favouriteTournaments ->
            Log.d(TAG, "TOURNAMENTS - Favourite tournaments count: ${favouriteTournaments.size}")
            Log.d(TAG, "TOURNAMENTS - Favourite league IDs: ${favouriteTournaments.map { it.leagueId }}")

            when (matchesResource) {
                is Resource.Success -> {
                    Log.d(TAG, "TOURNAMENTS - Total matches: ${matchesResource.data?.size ?: 0}")
                    val favouriteLeagueIds = favouriteTournaments.map { it.leagueId }.toSet()

                    if (favouriteLeagueIds.isEmpty()) {
                        Log.d(TAG, "TOURNAMENTS - No favourite tournaments, returning empty list")
                        Resource.Success(emptyList())
                    } else {
                        // Фильтруем матчи по league_id
                        val filteredMatches = matchesResource.data?.filter { match ->
                            match.league_id != null && match.league_id in favouriteLeagueIds
                        } ?: emptyList()

                        Log.d(TAG, "TOURNAMENTS - Filtered matches count: ${filteredMatches.size}")
                        Resource.Success(filteredMatches)
                    }
                }
                is Resource.Error -> {
                    Log.e(TAG, "TOURNAMENTS - Error loading matches: ${matchesResource.message}")
                    Resource.Error(matchesResource.message ?: "Ошибка загрузки матчей")
                }
                is Resource.Loading -> {
                    Log.d(TAG, "TOURNAMENTS - Loading matches...")
                    Resource.Loading()
                }
            }
        }
    }

    /**
     * Фильтрация матчей по избранным командам
     * Матч попадает в список если home_team.team_id или away_team.team_id
     * есть в списке избранных команд
     */
    private fun getMatchesForFavouriteTeams(): Flow<Resource<List<DataModel>>> {
        Log.d(TAG, "getMatchesForFavouriteTeams() called")
        return combine(
            matchesRepository.getMatches(),
            favouritesRepository.getAllFavouriteTeams()
        ) { matchesResource, favouriteTeams ->
            Log.d(TAG, "TEAMS - Favourite teams count: ${favouriteTeams.size}")
            Log.d(TAG, "TEAMS - Favourite team IDs: ${favouriteTeams.map { it.teamId }}")

            when (matchesResource) {
                is Resource.Success -> {
                    Log.d(TAG, "TEAMS - Total matches: ${matchesResource.data?.size ?: 0}")
                    val favouriteTeamIds = favouriteTeams.map { it.teamId }.toSet()

                    if (favouriteTeamIds.isEmpty()) {
                        Log.d(TAG, "TEAMS - No favourite teams, returning empty list")
                        Resource.Success(emptyList())
                    } else {
                        // ДИАГНОСТИКА: логируем первые 5 матчей для отладки
                        matchesResource.data?.take(5)?.forEachIndexed { index, match ->
                            Log.d(TAG, "TEAMS - Match #$index: home_team.name=${match.home_team?.name}, home_team.team_id=${match.home_team?.team_id}")
                            Log.d(TAG, "TEAMS - Match #$index: away_team.name=${match.away_team?.name}, away_team.team_id=${match.away_team?.team_id}")
                        }

                        // Фильтруем матчи по team_id домашней или гостевой команды
                        val filteredMatches = matchesResource.data?.filter { match ->
                            val homeTeamId = match.home_team?.team_id
                            val awayTeamId = match.away_team?.team_id

                            val isMatch = (homeTeamId != null && homeTeamId in favouriteTeamIds) ||
                                         (awayTeamId != null && awayTeamId in favouriteTeamIds)

                            // ДИАГНОСТИКА: логируем каждое совпадение
                            if (isMatch) {
                                Log.d(TAG, "TEAMS - ✓ MATCH FOUND: ${match.home_team?.name} vs ${match.away_team?.name}, homeId=$homeTeamId, awayId=$awayTeamId")
                            }

                            isMatch
                        } ?: emptyList()

                        Log.d(TAG, "TEAMS - Filtered matches count: ${filteredMatches.size}")
                        if (filteredMatches.isEmpty() && favouriteTeamIds.isNotEmpty()) {
                            Log.w(TAG, "TEAMS - ⚠️ No matches found despite having favourite teams! Check if team_id matches.")
                        }
                        Resource.Success(filteredMatches)
                    }
                }
                is Resource.Error -> {
                    Log.e(TAG, "TEAMS - Error loading matches: ${matchesResource.message}")
                    Resource.Error(matchesResource.message ?: "Ошибка загрузки матчей")
                }
                is Resource.Loading -> {
                    Log.d(TAG, "TEAMS - Loading matches...")
                    Resource.Loading()
                }
            }
        }
    }

    /**
     * Фильтрация матчей по избранным игрокам
     *
     * TODO: Требует доступ к составам матчей (lineups)
     * Пока возвращает пустой список
     *
     * Future enhancement: парсить lineups каждого матча и проверять
     * наличие player_id из избранных игроков
     */
    private fun getMatchesForFavouritePlayers(): Flow<Resource<List<DataModel>>> {
        Log.d(TAG, "getMatchesForFavouritePlayers() called")
        return combine(
            matchesRepository.getMatches(),
            favouritesRepository.getAllFavouritePlayers()
        ) { matchesResource, favouritePlayers ->
            Log.d(TAG, "PLAYERS - Favourite players count: ${favouritePlayers.size}")
            Log.d(TAG, "PLAYERS - Favourite player IDs: ${favouritePlayers.map { it.playerId }}")
            Log.d(TAG, "PLAYERS - Favourite player names: ${favouritePlayers.map { it.playerName }}")

            when (matchesResource) {
                is Resource.Success -> {
                    Log.d(TAG, "PLAYERS - Total matches: ${matchesResource.data?.size ?: 0}")
                    Log.w(TAG, "PLAYERS - Фильтрация по игрокам пока не реализована (требует доступ к lineups)")
                    Log.w(TAG, "PLAYERS - Returning empty list")
                    // TODO: реализовать фильтрацию по составам матчей
                    // Пока возвращаем пустой список
                    Resource.Success(emptyList())
                }
                is Resource.Error -> {
                    Log.e(TAG, "PLAYERS - Error loading matches: ${matchesResource.message}")
                    Resource.Error(matchesResource.message ?: "Ошибка загрузки матчей")
                }
                is Resource.Loading -> {
                    Log.d(TAG, "PLAYERS - Loading matches...")
                    Resource.Loading()
                }
            }
        }
    }
}
