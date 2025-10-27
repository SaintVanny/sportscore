package com.example.livescore.data.remote.dto.apibaseball

/**
 * Статус Baseball игры
 *
 * Available Statuses (из документации API-Baseball):
 * - NS: Not Started
 * - IN1, IN2, IN3, IN4, IN5, IN6, IN7, IN8, IN9: Inning 1-9 (In Play)
 * - FT: Finished (Game Finished)
 * - POST: Postponed
 * - CANC: Cancelled
 * - INTR: Interrupted
 * - ABD: Abandoned
 *
 * Пример:
 * {
 *   "long": "Not Started",
 *   "short": "NS",
 *   "timer": null
 * }
 */
data class StatusDto(
    val long: String,       // Полное название статуса ("Not Started", "Finished", etc.)
    val short: String,      // Короткий код статуса ("NS", "FT", "IN5", etc.)
    val timer: String?      // Текущий период/инн (null для NS/FT, "Inning 5" для live)
)
