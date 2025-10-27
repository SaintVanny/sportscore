package com.example.livescore.data.remote.dto.apibaseball

/**
 * Данные одной Baseball игры (матча)
 *
 * Пример response из API-Baseball:
 * {
 *   "id": 59647,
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
data class GameResponse(
    val id: Int,                        // Уникальный ID игры
    val date: String,                   // ISO 8601 формат: "2023-08-26T23:00:00+00:00"
    val time: String,                   // Время начала: "23:00"
    val timestamp: Long,                // Unix timestamp
    val timezone: String,               // Временная зона: "UTC", "America/New_York", etc.
    val status: StatusDto,              // Статус игры (NS, IN1-IN9, FT, etc.)
    val league: BaseballLeagueDto,      // Лига (MLB, NPB, KBO, и т.д.)
    val country: BaseballCountryDto,    // Страна проведения
    val teams: BaseballTeamsDto,        // Команды (home/away)
    val scores: BaseballScoresDto?      // Счёт (может быть null для upcoming игр)
)
