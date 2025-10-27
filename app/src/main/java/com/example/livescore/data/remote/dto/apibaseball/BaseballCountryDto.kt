package com.example.livescore.data.remote.dto.apibaseball

/**
 * Данные страны Baseball матча
 *
 * Пример:
 * {
 *   "id": 5,
 *   "name": "USA",
 *   "code": "US",
 *   "flag": "https://media.api-sports.io/flags/us.svg"
 * }
 */
data class BaseballCountryDto(
    val id: Int?,           // Уникальный ID страны
    val name: String?,      // Название страны
    val code: String?,      // Код страны (ISO 3166-1 alpha-2)
    val flag: String?       // URL флага страны
)
