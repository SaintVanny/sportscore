package com.example.livescore.data.remote.dto.apibaseball

/**
 * Команды Baseball матча (домашняя и гостевая)
 *
 * Пример:
 * {
 *   "home": {...},
 *   "away": {...}
 * }
 */
data class BaseballTeamsDto(
    val home: BaseballTeamDto,  // Домашняя команда
    val away: BaseballTeamDto   // Гостевая команда
)
