package com.example.livescore.data.remote.dto.apimma

/**
 * Данные страны проведения боя
 *
 * Пример:
 * {
 *   "id": 5,
 *   "name": "USA",
 *   "code": "US",
 *   "flag": "https://media.api-sports.io/flags/us.svg"
 * }
 */
data class MmaCountryDto(
    val id: Int?,      // ID страны (может быть null)
    val name: String?, // Название страны: "USA", "Brazil", "Russia"
    val code: String?, // Код страны: "US", "BR", "RU"
    val flag: String?  // URL флага страны
)
