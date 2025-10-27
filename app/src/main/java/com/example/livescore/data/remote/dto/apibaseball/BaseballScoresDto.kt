package com.example.livescore.data.remote.dto.apibaseball

/**
 * Счёт Baseball матча
 *
 * Пример:
 * {
 *   "home": {
 *     "innings": {"1": 0, "2": 1, "3": 2},
 *     "total": 5
 *   },
 *   "away": {
 *     "innings": {"1": 1, "2": 1, "3": 1},
 *     "total": 3
 *   }
 * }
 *
 * NOTE: Для upcoming матчей scores может быть null
 */
data class BaseballScoresDto(
    val home: BaseballTeamScoreDto?,  // Детализированный счёт домашней команды
    val away: BaseballTeamScoreDto?   // Детализированный счёт гостевой команды
)
