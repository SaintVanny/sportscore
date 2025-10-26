package com.example.livescore.data.remote.dto.apivolleyball

/**
 * Информация о лиге/турнире в волейболе
 *
 * Реальный пример из API-Volleyball v1.0.1:
 * {
 *   "id": 24,
 *   "name": "Superliga Women",
 *   "type": "League",
 *   "logo": "https://media.api-sports.io/volley/leagues/24.png",
 *   "season": 2025
 * }
 */
data class VolleyballLeagueDto(
    val id: Int,            // Уникальный ID лиги
    val name: String,       // Название лиги
    val type: String?,      // Тип (например, "League", "Cup")
    val logo: String?,      // URL логотипа лиги
    val season: Int?        // Сезон как число (например, 2025)
)
