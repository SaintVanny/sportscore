package com.example.livescore.data.remote.dto.apibasketball

/**
 * Контейнер для команд в игре
 *
 * Содержит домашнюю и гостевую команды
 */
data class BasketballTeamsDto(
    val home: BasketballTeamDto,   // Домашняя команда
    val away: BasketballTeamDto    // Гостевая команда
)