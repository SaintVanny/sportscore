package com.example.livescore.data.remote.dto.apibasketball

/**
 * Информация о команде
 */
data class BasketballTeamDto(
    val id: Int,            // Уникальный ID команды
    val name: String,       // Название команды (например, "Los Angeles Lakers")
    val logo: String?       // URL логотипа команды (может быть null)
)
