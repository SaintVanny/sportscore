package com.example.livescore.data.remote.dto.apihockey

/**
 * Информация о стране
 */
data class HockeyCountryDto(
    val id: Int,        // Уникальный ID страны (например, 31 для USA, 4 для Canada)
    val name: String,   // Название страны ("USA", "Canada", "Russia", etc.)
    val code: String?,  // Код страны ISO ("US", "CA", "RU", etc.)
    val flag: String?   // URL флага страны (может быть null)
)
