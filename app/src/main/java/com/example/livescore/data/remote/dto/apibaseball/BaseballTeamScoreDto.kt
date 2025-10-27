package com.example.livescore.data.remote.dto.apibaseball

/**
 * DTO для счёта одной команды в Baseball
 *
 * Содержит детализацию по иннингам и общий счёт
 */
data class BaseballTeamScoreDto(
    /**
     * Детализация счёта по иннингам
     * Может быть null если игра ещё не началась
     * Пример: {"1": 0, "2": 1, "3": 2, ...}
     */
    val innings: Map<String, Int?>?,

    /**
     * Общий счёт команды (сумма всех иннингов)
     * Null если игра ещё не началась
     */
    val total: Int?
)
