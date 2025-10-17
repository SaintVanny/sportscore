package com.example.livescore.data.remote.repository

import com.example.livescore.data.local.dao.FavouritePlayersDao
import com.example.livescore.data.local.dao.FavouriteTeamsDao
import com.example.livescore.data.local.dao.FavouriteTournamentsDao
import com.example.livescore.data.local.entity.FavouritePlayersEntity
import com.example.livescore.data.local.entity.FavouriteTeamsEntity
import com.example.livescore.data.local.entity.FavouriteTournamentsEntity
import com.example.livescore.domain.repository.FavouritesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Реализация FavouritesRepository
 * Делегирует вызовы соответствующим DAO
 */
class FavouritesRepositoryImpl @Inject constructor(
    private val teamsDao: FavouriteTeamsDao,
    private val playersDao: FavouritePlayersDao,
    private val tournamentsDao: FavouriteTournamentsDao
) : FavouritesRepository {

    // === Команды ===

    override suspend fun addTeamToFavourites(team: FavouriteTeamsEntity) {
        teamsDao.insert(team)
    }

    override suspend fun removeTeamFromFavourites(teamId: Int) {
        teamsDao.delete(teamId)
    }

    override suspend fun isTeamFavourite(teamId: Int): Boolean {
        return teamsDao.isFavourite(teamId)
    }

    override fun getAllFavouriteTeams(): Flow<List<FavouriteTeamsEntity>> {
        return teamsDao.getAllFavouriteTeams()
    }

    // === Игроки ===

    override suspend fun addPlayerToFavourites(player: FavouritePlayersEntity) {
        playersDao.insert(player)
    }

    override suspend fun removePlayerFromFavourites(playerId: Int) {
        playersDao.delete(playerId)
    }

    override suspend fun isPlayerFavourite(playerId: Int): Boolean {
        return playersDao.isFavourite(playerId)
    }

    override fun getAllFavouritePlayers(): Flow<List<FavouritePlayersEntity>> {
        return playersDao.getAllFavouritePlayers()
    }

    // === Турниры ===

    override suspend fun addTournamentToFavourites(tournament: FavouriteTournamentsEntity) {
        tournamentsDao.insert(tournament)
    }

    override suspend fun removeTournamentFromFavourites(leagueId: Int) {
        tournamentsDao.delete(leagueId)
    }

    override suspend fun isTournamentFavourite(leagueId: Int): Boolean {
        return tournamentsDao.isFavourite(leagueId)
    }

    override fun getAllFavouriteTournaments(): Flow<List<FavouriteTournamentsEntity>> {
        return tournamentsDao.getAllFavouriteTournaments()
    }
}
