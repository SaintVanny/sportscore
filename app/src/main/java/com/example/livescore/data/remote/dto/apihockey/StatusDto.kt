package com.example.livescore.data.remote.dto.apihockey

/**
 * Статус хоккейного матча
 *
 * Возможные статусы (short):
 * - NS: Not Started (Не начался)
 * - P1: First Period (Первый период в игре)
 * - P2: Second Period (Второй период в игре)
 * - P3: Third Period (Третий период в игре)
 * - OT: Over Time (Овертайм в игре)
 * - PT: Penalties Time (Буллиты в игре)
 * - BT: Break Time (Перерыв между периодами)
 * - FT: Finished (Завершён)
 * - AOT: After Over Time (Завершён после овертайма)
 * - AP: After Penalties (Завершён после буллитов)
 * - POST: Postponed (Отложен)
 * - CANC: Cancelled (Отменён)
 * - INTR: Interrupted (Прерван)
 * - ABD: Abandoned (Заброшен)
 * - AW: Awarded (Присуждена победа)
 */
data class StatusDto(
    val long: String,   // Полное описание: "First Period", "Game Finished", etc.
    val short: String   // Короткий код: "P1", "FT", "AOT", etc.
)
