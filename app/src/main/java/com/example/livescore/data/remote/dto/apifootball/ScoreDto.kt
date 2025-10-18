package com.example.livescore.data.remote.dto.apifootball

/**
 * Детальный счёт матча по периодам
 */
data class ScoreDto(
    val halftime: ScorePeriodDto,   // Счёт на перерыве
    val fulltime: ScorePeriodDto,   // Счёт в конце основного времени
    val extratime: ScorePeriodDto,  // Счёт после дополнительного времени
    val penalty: ScorePeriodDto     // Счёт после пенальти
)

/**
 * Счёт за определённый период
 */
data class ScorePeriodDto(
    val home: Int?,  // Голы домашней команды (null если период не завершён)
    val away: Int?   // Голы гостевой команды (null если период не завершён)
)
