package com.example.livescore.data.remote.dto.apivolleyball

/**
 * Элемент массива response от API-Volleyball v1.0.1
 *
 * Содержит всю информацию об игре: дата, время, статус, команды, счет, сеты, лига, и т.д.
 *
 * КЛЮЧЕВЫЕ ОСОБЕННОСТИ Volleyball API:
 * 1. scores - простые числа (количество выигранных сетов)
 * 2. periods - детализация очков по каждому сету (first, second, third, fourth, fifth)
 * 3. status.short - может быть NS, S1-S5 (Set 1-5), FT, POST, CANC, и т.д.
 * 4. Матч может длиться 3-5 сетов (зависит от регламента)
 */
data class GameResponse(
    val id: Int,                            // Уникальный ID игры
    val date: String,                       // Дата в формате "YYYY-MM-DD" (например, "2025-10-23")
    val time: String,                       // Время (например, "00:30")
    val timestamp: Long,                    // Unix timestamp
    val timezone: String,                   // Временная зона (например, "UTC")
    val week: String?,                      // Неделя (может быть null)
    val stage: String?,                     // Стадия турнира (например, "Final", "Semi-final")
    val status: StatusDto,                  // Статус игры (NS, S1-S5, FT, POST, CANC, и т.д.)
    val country: VolleyballCountryDto,      // Информация о стране
    val league: VolleyballLeagueDto,        // Информация о лиге
    val teams: VolleyballTeamsDto,          // Команды (home, away)
    val scores: VolleyballScoresDto,        // Счет - количество выигранных сетов
    val periods: VolleyballPeriodsDto?      // Детали по очкам в каждом сете (может быть null для будущих игр)
)
