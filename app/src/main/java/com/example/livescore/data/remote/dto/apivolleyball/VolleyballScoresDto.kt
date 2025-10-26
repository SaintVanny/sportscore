package com.example.livescore.data.remote.dto.apivolleyball

/**
 * Счёт в волейболе - количество выигранных сетов
 *
 * Реальный ответ API-Volleyball v1.0.1:
 * {
 *   "scores": {
 *     "home": 3,
 *     "away": 0
 *   }
 * }
 *
 * ВАЖНО: scores содержит только итоговое количество выигранных сетов.
 * Детали по очкам в каждом сете находятся в отдельном поле "periods"
 */
data class VolleyballScoresDto(
    val home: Int?,   // Количество выигранных сетов домашней командой
    val away: Int?    // Количество выигранных сетов гостевой командой
)
