package com.example.livescore.data.remote.dto.apivolleyball

/**
 * DTO для детализации очков по сетам в волейболе
 *
 * Реальный ответ API-Volleyball v1.0.1:
 * {
 *   "periods": {
 *     "first": {"home": 25, "away": 21},
 *     "second": {"home": 25, "away": 17},
 *     "third": {"home": 25, "away": 14},
 *     "fourth": {"home": null, "away": null},
 *     "fifth": {"home": null, "away": null}
 *   }
 * }
 *
 * Каждый период (сет) содержит очки обеих команд
 */
data class VolleyballPeriodsDto(
    val first: PeriodScoreDto?,
    val second: PeriodScoreDto?,
    val third: PeriodScoreDto?,
    val fourth: PeriodScoreDto?,
    val fifth: PeriodScoreDto?
)

/**
 * Очки в одном сете
 */
data class PeriodScoreDto(
    val home: Int?,
    val away: Int?
)
