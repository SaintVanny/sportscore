package com.example.livescore.data.remote.dto.apibaseball

/**
 * Данные Baseball лиги
 *
 * Пример:
 * {
 *   "id": 1,
 *   "name": "MLB",
 *   "type": "league",
 *   "logo": "https://media.api-sports.io/baseball/leagues/1.png",
 *   "season": 2023
 * }
 */
data class BaseballLeagueDto(
    val id: Int,            // Уникальный ID лиги
    val name: String?,      // Название лиги
    val type: String?,      // Тип (league, cup)
    val logo: String?,      // URL логотипа лиги
    val season: Int?        // Сезон (год)
)
