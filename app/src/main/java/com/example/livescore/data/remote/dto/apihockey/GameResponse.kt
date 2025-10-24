package com.example.livescore.data.remote.dto.apihockey

/**
 * Элемент массива response от API-Hockey v1
 *
 * Содержит всю информацию об игре: дата, время, статус, команды, счет, периоды, лига, и т.д.
 *
 * КЛЮЧЕВЫЕ ОТЛИЧИЯ от Basketball API:
 * 1. scores - прямые числа {home: Int, away: Int}, не объект с quarters
 * 2. periods - НОВОЕ поле со структурой {first, second, third, overtime, penalties}
 * 3. league.season - INTEGER (2025), не STRING ("2025-2026")
 * 4. timer - НОВОЕ nullable поле (время в игре, например "15:23")
 */
data class GameResponse(
    val id: Int,                            // Уникальный ID игры
    val date: String,                       // Дата в формате ISO 8601 (например, "2025-10-23T00:30:00+00:00")
    val time: String,                       // Время (например, "00:30")
    val timestamp: Long,                    // Unix timestamp
    val timezone: String,                   // Временная зона (например, "UTC")
    val week: String?,                      // Неделя (может быть null)
    val timer: String?,                     // НОВОЕ: текущее время в игре (например, "15:23" во время P1/P2/P3)
    val status: StatusDto,                  // Статус игры (NS, P1-P3, FT, AOT, AP, etc.)
    val country: HockeyCountryDto,          // Информация о стране
    val league: HockeyLeagueDto,            // Информация о лиге
    val teams: HockeyTeamsDto,              // Команды (home, away)
    val scores: HockeyScoresDto,            // Счет (прямые числа: home, away)
    val periods: HockeyPeriodsDto,          // НОВОЕ: счет по периодам (first, second, third, overtime, penalties)
    val events: Boolean                     // Доступны ли events для этой игры
)
