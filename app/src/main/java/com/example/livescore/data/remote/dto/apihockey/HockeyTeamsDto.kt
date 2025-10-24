package com.example.livescore.data.remote.dto.apihockey

/**
 * Обёртка для домашней и гостевой команд
 */
data class HockeyTeamsDto(
    val home: HockeyTeamDto,  // Домашняя команда
    val away: HockeyTeamDto   // Гостевая команда
)
