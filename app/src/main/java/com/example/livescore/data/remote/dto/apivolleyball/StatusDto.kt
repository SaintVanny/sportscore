package com.example.livescore.data.remote.dto.apivolleyball

/**
 * Статус игры в волейболе
 *
 * Доступные значения short:
 * - NS: Not Started (матч не начался)
 * - S1: Set 1 (идёт 1-й сет)
 * - S2: Set 2 (идёт 2-й сет)
 * - S3: Set 3 (идёт 3-й сет)
 * - S4: Set 4 (идёт 4-й сет, если счет 2:1)
 * - S5: Set 5 (идёт 5-й сет, если счет 2:2)
 * - AW: Awarded (технический результат)
 * - POST: Postponed (отложен)
 * - CANC: Cancelled (отменён)
 * - INTR: Interrupted (прерван)
 * - ABD: Abandoned (досрочно завершён)
 * - FT: Finished (матч завершён)
 *
 * Примеры:
 * {"long": "Not Started", "short": "NS"}
 * {"long": "Set 3", "short": "S3"}
 * {"long": "Game Finished", "short": "FT"}
 */
data class StatusDto(
    val long: String?,  // Полное название статуса (может быть null в некоторых ответах API)
    val short: String?  // Короткое обозначение (может быть null в некоторых ответах API)
)
