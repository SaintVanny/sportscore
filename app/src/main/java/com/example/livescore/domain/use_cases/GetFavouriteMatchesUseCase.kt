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
        return when (tab) {
//            FavouriteTab.TOURNAMENTS -> getMatchesForFavouriteTournaments()
            FavouriteTab.TEAMS -> getMatchesForFavouriteTeams()
            FavouriteTab.PLAYERS -> getMatchesForFavouritePlayers()
        }
    }

    /**
     * Фильтрация матчей по избранным турнирам
     * Матч попадает в список если match.league_id есть в списке избранных турниров
     */
    private fun getMatchesForFavouriteTournaments(): Flow<Resource<List<DataModel>>> {
        return combine(
            matchesRepository.getMatches(),
            favouritesRepository.getAllFavouriteTournaments()
        ) { matchesResource, favouriteTournaments ->
            when (matchesResource) {
                is Resource.Success -> {
                    val favouriteLeagueIds = favouriteTournaments.map { it.leagueId }.toSet()

                    if (favouriteLeagueIds.isEmpty()) {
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
                    Resource.Error(matchesResource.message ?: "Ошибка загрузки матчей")
                }
                is Resource.Loading -> {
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
        return combine(
            matchesRepository.getMatches(),
            favouritesRepository.getAllFavouriteTeams()
        ) { matchesResource, favouriteTeams ->
            when (matchesResource) {
                is Resource.Success -> {
                    val favouriteTeamIds = favouriteTeams.map { it.teamId }.toSet()

                    if (favouriteTeamIds.isEmpty()) {
                        Resource.Success(emptyList())
                    } else {
                        // Фильтруем матчи по team_id домашней или гостевой команды
                        val filteredMatches = matchesResource.data?.filter { match ->
                            val homeTeamId = match.home_team?.team_id
                            val awayTeamId = match.away_team?.team_id

                            (homeTeamId != null && homeTeamId in favouriteTeamIds) ||
                            (awayTeamId != null && awayTeamId in favouriteTeamIds)
                        } ?: emptyList()

                        Log.d(TAG, "TEAMS - Filtered matches count: ${filteredMatches.size}")
                        Resource.Success(filteredMatches)
                    }
                }
                is Resource.Error -> {
                    Resource.Error(matchesResource.message ?: "Ошибка загрузки матчей")
                }
                is Resource.Loading -> {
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
        return combine(
            matchesRepository.getMatches(),
            favouritesRepository.getAllFavouritePlayers()
        ) { matchesResource, favouritePlayers ->
            when (matchesResource) {
                is Resource.Success -> {
                    // TODO: реализовать фильтрацию по составам матчей (требует доступ к lineups)
                    // Пока возвращаем пустой список
                    Resource.Success(emptyList())
                }
                is Resource.Error -> {
                    Resource.Error(matchesResource.message ?: "Ошибка загрузки матчей")
                }
                is Resource.Loading -> {
                    Resource.Loading()
                }
            }
        }
    }
}
