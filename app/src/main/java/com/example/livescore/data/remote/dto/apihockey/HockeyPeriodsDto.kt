package com.example.livescore.data.remote.dto.apihockey

/**
 * Счёт по периодам в хоккее (НОВОЕ поле, специфичное для Hockey API)
 *
 * Все поля - STRING формата "X-Y" где X - домашние, Y - гости
 * Примеры:
 * - "first": "0-1" означает 0:1 в первом периоде
 * - "overtime": "0-1" означает 0:1 в овертайме
 * - "penalties": null означает не было буллитов
 *
 * Структура в API:
 * "periods": {
 *   "first": "0-1",
 *   "second": "0-0",
 *   "third": "1-0",
 *   "overtime": "0-1",
 *   "penalties": null
 * }
 */
data class HockeyPeriodsDto(
    val first: String?,      // Счёт в первом периоде: "X-Y" или null
    val second: String?,     // Счёт во втором периоде: "X-Y" или null
    val third: String?,      // Счёт в третьем периоде: "X-Y" или null
    val overtime: String?,   // Счёт в овертайме: "X-Y" или null (если не было)
    val penalties: String?   // Счёт в буллитах: "X-Y" или null (если не было)
)
