package com.example.livescore.domain.models

/**
 * Enum для определения типа избранной сущности
 * Используется в диалоге подтверждения и логике добавления в избранное
 */
enum class FavouriteEntityType {
    TEAM,
    PLAYER,
    TOURNAMENT
}

/**
 * Sealed class для представления избранной сущности
 * Обеспечивает типобезопасность при работе с разными типами избранного
 */
sealed class FavouriteEntity {
    /**
     * Избранная команда
     */
    data class Team(
        val teamId: Int,
        val teamName: String,
        val logo: String?
    ) : FavouriteEntity()

    /**
     * Избранный игрок
     */
    data class Player(
        val playerId: Int,
        val playerName: String,
        val teamName: String?
    ) : FavouriteEntity()

    /**
     * Избранный турнир/лига
     */
    data class Tournament(
        val leagueId: Int,
        val leagueName: String
    ) : FavouriteEntity()
}
