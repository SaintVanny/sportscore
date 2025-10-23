package com.example.livescore.data.remote.dto.apibasketball

/**
 * Элемент массива response от API-Basketball
 *
 * Содержит всю информацию об игре: дата, время, статус, команды, счет, лига, и т.д.
 */
data class GameResponse(
    val id: Int,                            // Уникальный ID игры
    val date: String,                       // Дата в формате ISO 8601 (например, "2019-11-23T20:00:00+00:00")
    val time: String,                       // Время (например, "20:00")
    val timestamp: Long,                    // Unix timestamp
    val timezone: String,                   // Временная зона (например, "UTC")
    val stage: String?,                     // Стадия турнира (например, "NBA - Regular Season")
    val week: String?,                      // Неделя (может быть null)
    val status: StatusDto,                  // Статус игры
    val league: BasketballLeagueDto,        // Информация о лиге
    val country: BasketballCountryDto,      // Информация о стране
    val teams: BasketballTeamsDto,          // Команды (home, away)
    val scores: BasketballScoresDto,        // Счет по четвертям и итоговый
    val venue: String? = null               // Название стадиона (может быть null)
)