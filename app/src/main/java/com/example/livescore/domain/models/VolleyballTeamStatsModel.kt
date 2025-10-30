package com.example.livescore.domain.models

/**
 * Domain модель для статистики команды в волейболе
 *
 * Содержит детальную статистику команды в определённой лиге/сезоне
 */
data class VolleyballTeamStatsModel(
    // Информация о команде и лиге
    val teamId: Int,
    val teamName: String,
    val teamLogo: String?,
    val leagueId: Int,
    val leagueName: String,
    val season: String,

    // Статистика игр
    val gamesPlayed: GameStats,
    val wins: GameStats,
    val losses: GameStats,

    // Статистика очков
    val pointsFor: PointStats,
    val pointsAgainst: PointStats,

    // Статистика сетов
    val setsFor: SetStats,
    val setsAgainst: SetStats
) {
    /**
     * Процент побед
     */
    val winPercentage: Float
        get() = if (gamesPlayed.total > 0) {
            (wins.total.toFloat() / gamesPlayed.total) * 100
        } else 0f

    /**
     * Разница очков
     */
    val pointsDifference: Int
        get() = pointsFor.total - pointsAgainst.total

    /**
     * Разница сетов
     */
    val setsDifference: Int
        get() = setsFor.total - setsAgainst.total
}

/**
 * Статистика игр с разбивкой по дому/гостям
 */
data class GameStats(
    val home: Int,
    val away: Int,
    val total: Int
)

/**
 * Статистика очков с разбивкой по дому/гостям
 */
data class PointStats(
    val home: Int,
    val away: Int,
    val total: Int
)

/**
 * Статистика сетов с разбивкой по дому/гостям
 */
data class SetStats(
    val home: Int,
    val away: Int,
    val total: Int
)
