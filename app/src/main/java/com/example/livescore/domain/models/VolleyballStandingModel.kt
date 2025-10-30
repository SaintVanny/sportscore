package com.example.livescore.domain.models

/**
 * Domain модель для турнирной таблицы волейбола
 *
 * Представляет одну запись в турнирной таблице
 */
data class VolleyballStandingModel(
    val position: Int,                  // Позиция в таблице
    val teamId: Int,                    // ID команды
    val teamName: String,               // Название команды
    val teamLogo: String?,              // Логотип команды
    val gamesPlayed: Int,               // Сыграно матчей
    val wins: Int,                      // Победы
    val losses: Int,                    // Поражения
    val pointsFor: Int,                 // Набранные очки
    val pointsAgainst: Int,             // Пропущенные очки
    val pointsDifference: Int,          // Разница очков
    val tablePoints: Int?               // Очки в турнирной таблице (если применимо)
) {
    /**
     * Процент побед команды
     */
    val winPercentage: Float
        get() = if (gamesPlayed > 0) (wins.toFloat() / gamesPlayed) * 100 else 0f
}

/**
 * Обёртка для группы турнирной таблицы
 *
 * В некоторых лигах может быть несколько групп/дивизионов
 */
data class VolleyballStandingsGroup(
    val standings: List<VolleyballStandingModel>
)
