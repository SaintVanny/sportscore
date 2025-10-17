package com.example.livescore.domain.use_cases

import com.example.livescore.data.local.entity.FavouritePlayersEntity
import com.example.livescore.data.local.entity.FavouriteTeamsEntity
import com.example.livescore.data.local.entity.FavouriteTournamentsEntity
import com.example.livescore.domain.models.FavouriteEntity
import com.example.livescore.domain.repository.FavouritesRepository
import javax.inject.Inject

/**
 * Use Case для добавления сущности в избранное
 * Обрабатывает все типы сущностей (Team, Player, Tournament) через sealed class
 */
class AddToFavouritesUseCase @Inject constructor(
    private val repository: FavouritesRepository
) {
    /**
     * Добавить сущность в избранное
     * @param entity - избранная сущность (Team/Player/Tournament)
     */
    suspend operator fun invoke(entity: FavouriteEntity) {
        when (entity) {
            is FavouriteEntity.Team -> {
                repository.addTeamToFavourites(
                    FavouriteTeamsEntity(
                        teamId = entity.teamId,
                        teamName = entity.teamName,
                        logo = entity.logo
                    )
                )
            }
            is FavouriteEntity.Player -> {
                repository.addPlayerToFavourites(
                    FavouritePlayersEntity(
                        playerId = entity.playerId,
                        playerName = entity.playerName,
                        teamName = entity.teamName
                    )
                )
            }
            is FavouriteEntity.Tournament -> {
                repository.addTournamentToFavourites(
                    FavouriteTournamentsEntity(
                        leagueId = entity.leagueId,
                        leagueName = entity.leagueName
                    )
                )
            }
        }
    }
}
