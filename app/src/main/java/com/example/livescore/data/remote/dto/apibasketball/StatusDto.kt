package com.example.livescore.data.remote.dto.apibasketball

/**
 * Статус игры в Basketball API
 *
 * Примеры:
 * - NS (Not Started) - игра еще не началась
 * - Q1, Q2, Q3, Q4 - четверти (в процессе)
 * - HT (Halftime) - перерыв между половинами
 * - OT (Overtime) - овертайм
 * - FT (Full Time) - игра завершена
 * - AOT (After Overtime) - завершена после овертайма
 * - POST (Postponed) - перенесена
 * - CANC (Cancelled) - отменена
 * - SUSP (Suspended) - приостановлена
 * - ABD (Abandoned) - прервана
 * - AWD (Awarded) - техническая победа
 */
data class StatusDto(
    val long: String,   // Полное описание (например, "Game Finished", "Not Started")
    val short: String   // Короткий код (например, "FT", "NS", "Q1")
)