package com.example.livescore.data.remote.dto.apihockey

/**
 * Информация о хоккейной команде
 */
data class HockeyTeamDto(
    val id: Int,        // Уникальный ID команды (например, 675 для Calgary Flames)
    val name: String,   // Название команды (например, "Calgary Flames")
    val logo: String?   // URL логотипа команды (может быть null)
)
