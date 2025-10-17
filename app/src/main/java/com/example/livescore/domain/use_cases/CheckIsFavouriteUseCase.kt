package com.example.livescore.domain.use_cases

import com.example.livescore.domain.repository.FavouritesRepository
import javax.inject.Inject

/**
 * Use Case для проверки, находится ли сущность в избранном
 * Предоставляет отдельные методы для каждого типа сущности
 */
class CheckIsFavouriteUseCase @Inject constructor(
    private val repository: FavouritesRepository
) {
    /**
     * Проверить, находится ли команда в избранном
     */
    suspend fun isTeamFavourite(teamId: Int): Boolean {
        return repository.isTeamFavourite(teamId)
    }

    /**
     * Проверить, находится ли игрок в избранном
     */
    suspend fun isPlayerFavourite(playerId: Int): Boolean {
        return repository.isPlayerFavourite(playerId)
    }

    /**
     * Проверить, находится ли турнир в избранном
     */
    suspend fun isTournamentFavourite(leagueId: Int): Boolean {
        return repository.isTournamentFavourite(leagueId)
    }
}
