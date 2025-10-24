package com.example.livescore.data.remote.dto.apihockey

/**
 * Счёт в хоккее - прямые числа (отличие от Basketball!)
 *
 * В Hockey API структура scores проще:
 * "scores": {
 *   "home": 1,
 *   "away": 2
 * }
 *
 * В отличие от Basketball, где scores - это объект с quarter_1, quarter_2, total, etc.
 */
data class HockeyScoresDto(
    val home: Int,  // Итоговый счёт домашней команды
    val away: Int   // Итоговый счёт гостевой команды
)
