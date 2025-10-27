package com.example.livescore.data.remote.dto.apibaseball

/**
 * Данные одной Baseball команды
 *
 * Пример:
 * {
 *   "id": 5,
 *   "name": "New York Yankees",
 *   "logo": "https://media.api-sports.io/baseball/teams/5.png"
 * }
 */
data class BaseballTeamDto(
    val id: Int,            // Уникальный ID команды
    val name: String,       // Название команды
    val logo: String?       // URL логотипа команды (может быть null)
)
