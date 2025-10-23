package com.example.livescore.data.remote.dto.apibasketball

/**
 * Контейнер для счёта обеих команд
 *
 * Содержит детальный счет домашней и гостевой команды по четвертям
 */
data class BasketballScoresDto(
    val home: ScoreDetailDto,   // Детальный счет домашней команды
    val away: ScoreDetailDto    // Детальный счет гостевой команды
)