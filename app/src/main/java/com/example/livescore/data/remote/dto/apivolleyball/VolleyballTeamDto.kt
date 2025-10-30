package com.example.livescore.data.remote.dto.apivolleyball

/**
 * Информация о команде в волейболе
 *
 * Пример:
 * {
 *   "id": 1234,
 *   "name": "Brazil National Team",
 *   "logo": "https://media.api-sports.io/volleyball/teams/1234.png"
 * }
 */
data class VolleyballTeamDto(
    val id: Int,            // Уникальный ID команды
    val name: String?,      // Название команды (может быть null в некоторых ответах API)
    val logo: String?       // URL логотипа (может быть null)
)
