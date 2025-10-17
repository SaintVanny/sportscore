package com.example.livescore.domain.repository

import com.example.livescore.data.local.entity.FavouritePlayersEntity
import com.example.livescore.data.local.entity.FavouriteTeamsEntity
import com.example.livescore.data.local.entity.FavouriteTournamentsEntity
import kotlinx.coroutines.flow.Flow

/**
 * Repository интерфейс для работы с избранным
 * Предоставляет методы для добавления, удаления и проверки всех типов избранных сущностей
 */
interface FavouritesRepository {

    // === Команды ===

    /**
     * Добавить команду в избранное
     */
    suspend fun addTeamToFavourites(team: FavouriteTeamsEntity)

    /**
     * Удалить команду из избранного
     */
    suspend fun removeTeamFromFavourites(teamId: Int)

    /**
     * Проверить, находится ли команда в избранном
     */
    suspend fun isTeamFavourite(teamId: Int): Boolean

    /**
     * Получить все избранные команды как Flow
     */
    fun getAllFavouriteTeams(): Flow<List<FavouriteTeamsEntity>>

    // === Игроки ===

    /**
     * Добавить игрока в избранное
     */
    suspend fun addPlayerToFavourites(player: FavouritePlayersEntity)

    /**
     * Удалить игрока из избранного
     */
    suspend fun removePlayerFromFavourites(playerId: Int)

    /**
     * Проверить, находится ли игрок в избранном
     */
    suspend fun isPlayerFavourite(playerId: Int): Boolean

    /**
     * Получить всех избранных игроков как Flow
     */
    fun getAllFavouritePlayers(): Flow<List<FavouritePlayersEntity>>

    // === Турниры ===

    /**
     * Добавить турнир в избранное
     */
    suspend fun addTournamentToFavourites(tournament: FavouriteTournamentsEntity)

    /**
     * Удалить турнир из избранного
     */
    suspend fun removeTournamentFromFavourites(leagueId: Int)

    /**
     * Проверить, находится ли турнир в избранном
     */
    suspend fun isTournamentFavourite(leagueId: Int): Boolean

    /**
     * Получить все избранные турниры как Flow
     */
    fun getAllFavouriteTournaments(): Flow<List<FavouriteTournamentsEntity>>
}
