package com.example.livescore.data.remote.dto.apifootball

/**
 * Голы (текущий счёт матча)
 */
data class GoalsDto(
    val home: Int?,  // Голы домашней команды (null если матч не начался)
    val away: Int?   // Голы гостевой команды (null если матч не начался)
)
