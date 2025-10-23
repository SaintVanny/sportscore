package com.example.livescore.data.remote.dto.apibasketball

/**
 * Информация о стране
 */
data class BasketballCountryDto(
    val id: Int?,           // Уникальный ID страны
    val name: String?,      // Название страны (например, "USA")
    val code: String?,      // Код страны (например, "US")
    val flag: String?       // URL флага страны
)