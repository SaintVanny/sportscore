package com.example.livescore.data.remote.dto.apibasketball

/**
 * Информация о лиге/турнире
 */
data class BasketballLeagueDto(
    val id: Int,            // Уникальный ID лиги (например, 12 для NBA)
    val name: String,       // Название лиги (например, "NBA")
    val type: String?,      // Тип турнира (например, "League" или "Cup")
    val season: String?,    // Сезон (например, "2019-2020")
    val logo: String?       // URL логотипа лиги
)