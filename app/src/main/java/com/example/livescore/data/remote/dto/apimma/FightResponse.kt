package com.example.livescore.data.remote.dto.apimma

/**
 * Данные одного боя MMA
 *
 * Пример response из API-MMA:
 * {
 *   "id": 879,
 *   "date": "2023-08-26T23:00:00+00:00",
 *   "time": "23:00",
 *   "timestamp": 1693090800,
 *   "timezone": "UTC",
 *   "status": {...},
 *   "league": {...},
 *   "country": {...},
 *   "teams": {...},
 *   "scores": {...}
 * }
 */
data class FightResponse(
    val id: Int,                    // Уникальный ID боя
    val date: String,               // ISO 8601 формат: "2023-08-26T23:00:00+00:00"
    val time: String,               // Время начала: "23:00"
    val timestamp: Long,            // Unix timestamp
    val timezone: String,           // Временная зона: "UTC", "Europe/London", etc.
    val status: StatusDto,          // Статус боя (NS, LIVE, FT, etc.)
    val league: MmaLeagueDto,       // Организация (UFC, Bellator, ONE Championship)
    val country: MmaCountryDto,     // Страна проведения
    val teams: MmaTeamsDto,         // Бойцы (home/away)
    val scores: MmaScoresDto?       // Счёт (может быть null для upcoming боёв)
)
