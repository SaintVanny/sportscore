package com.example.livescore.data.remote.dto.apimma

/**
 * Статус боя MMA
 *
 * Available Statuses (из документации API-MMA):
 * - NS: Not Started
 * - IN: Intros
 * - PF: Pre-fight
 * - LIVE: In Progress
 * - EOR: End of Round
 * - FT: Finished
 * - WO: Walkouts
 * - CANC: Cancelled (Fight cancelled and not rescheduled)
 * - PST: Postponed (Fight postponed and waiting for a new fight date)
 *
 * Пример:
 * {
 *   "long": "In Progress",
 *   "short": "LIVE",
 *   "timer": "Round 2"
 * }
 */
data class StatusDto(
    val long: String,    // Полное название: "Not Started", "In Progress", "Finished"
    val short: String,   // Короткий код: "NS", "LIVE", "FT", "EOR", etc.
    val timer: String?   // Текущий раунд: "Round 2", "Round 3", null для NS/FT
)
