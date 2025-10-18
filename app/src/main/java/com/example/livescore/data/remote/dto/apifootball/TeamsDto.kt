package com.example.livescore.data.remote.dto.apifootball

/**
 * Команды матча (домашняя и гостевая)
 */
data class TeamsDto(
    val home: TeamDto,  // Домашняя команда
    val away: TeamDto   // Гостевая команда
)

/**
 * Информация о команде
 */
data class TeamDto(
    val id: Int,            // ID команды
    val name: String,       // Название команды
    val logo: String?,      // URL логотипа
    val winner: Boolean?    // Победитель (true/false/null если ничья или матч не окончен)
)
