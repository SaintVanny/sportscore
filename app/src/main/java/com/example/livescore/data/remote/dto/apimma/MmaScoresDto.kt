package com.example.livescore.data.remote.dto.apimma

/**
 * Счёт боя MMA
 *
 * В MMA счёт может представлять:
 * - Количество выигранных раундов
 * - 1-0 для winner/loser (для завершённых боёв)
 * - 0-0 для upcoming/ongoing боёв
 *
 * Пример:
 * {
 *   "home": 2,
 *   "away": 0
 * }
 *
 * Примечание: Может быть null для upcoming боёв
 */
data class MmaScoresDto(
    val home: Int?,  // Счёт первого бойца (может быть null)
    val away: Int?   // Счёт второго бойца (может быть null)
)
