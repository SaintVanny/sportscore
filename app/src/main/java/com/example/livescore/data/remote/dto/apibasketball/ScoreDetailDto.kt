package com.example.livescore.data.remote.dto.apibasketball

/**
 * Детальный счет команды по четвертям и итоговый
 *
 * Все поля nullable, так как для upcoming игр счет отсутствует
 */
data class ScoreDetailDto(
    val quarter_1: Int? = null,     // Счет в 1-й четверти
    val quarter_2: Int? = null,     // Счет во 2-й четверти
    val quarter_3: Int? = null,     // Счет в 3-й четверти
    val quarter_4: Int? = null,     // Счет в 4-й четверти
    val over_time: Int? = null,     // Счет в овертайме (если был)
    val total: Int? = null          // Итоговый счет
)