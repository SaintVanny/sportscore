package com.example.livescore.data.remote.dto.apifootball

/**
 * Информация о лиге/турнире
 */
data class LeagueDto(
    val id: Int,            // ID лиги
    val name: String,       // Название лиги
    val country: String,    // Страна
    val logo: String?,      // URL логотипа лиги
    val flag: String?,      // URL флага страны
    val season: Int,        // Сезон (год)
    val round: String?,     // Раунд (например, "Regular Season - 10")
    val standings: Boolean? // Есть ли турнирная таблица
)
