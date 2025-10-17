package com.example.livescore.domain.use_cases

import com.example.livescore.domain.models.FavouriteEntity
import com.example.livescore.domain.repository.FavouritesRepository
import javax.inject.Inject

/**
 * Use Case для удаления сущности из избранного
 * Обрабатывает все типы сущностей (Team, Player, Tournament) через sealed class
 */
class RemoveFromFavouritesUseCase @Inject constructor(
    private val repository: FavouritesRepository
) {
    /**
     * Удалить сущность из избранного
     * @param entity - избранная сущность (Team/Player/Tournament)
     */
    suspend operator fun invoke(entity: FavouriteEntity) {
        when (entity) {
            is FavouriteEntity.Team -> {
                repository.removeTeamFromFavourites(entity.teamId)
            }
            is FavouriteEntity.Player -> {
                repository.removePlayerFromFavourites(entity.playerId)
            }
            is FavouriteEntity.Tournament -> {
                repository.removeTournamentFromFavourites(entity.leagueId)
            }
        }
    }
}
