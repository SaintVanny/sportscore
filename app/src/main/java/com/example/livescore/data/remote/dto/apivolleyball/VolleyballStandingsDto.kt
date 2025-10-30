package com.example.livescore.data.remote.dto.apivolleyball

/**
 * DTO для ответа API Volleyball Standings
 *
 * GET /standings?league=3&season=2021
 *
 * Структура ответа:
 * {
 *   "get": "standings",
 *   "parameters": {"league": "3", "season": "2021"},
 *   "results": 1,
 *   "response": [
 *     [
 *       {
 *         "position": 1,
 *         "team": {...},
 *         "league": {...},
 *         "country": {...},
 *         "games": {...},
 *         "points": {...}
 *       },
 *       ...
 *     ]
 *   ]
 * }
 */
data class ApiVolleyballStandingsResponse(
    val get: String,
    val parameters: Map<String, Any>,
    val errors: Any?,
    val results: Int,
    val response: List<List<StandingDto>>  // Массив групп, каждая группа - массив команд
)

/**
 * DTO для одной записи в турнирной таблице
 */
data class StandingDto(
    val position: Int?,              // Позиция в таблице
    val team: StandingTeamDto?,      // Информация о команде
    val league: StandingLeagueDto?,  // Информация о лиге
    val country: StandingCountryDto?, // Информация о стране
    val games: StandingGamesDto?,    // Статистика игр
    val points: StandingPointsDto?   // Очки
)

/**
 * DTO для команды в турнирной таблице
 */
data class StandingTeamDto(
    val id: Int?,
    val name: String?,
    val logo: String?
)

/**
 * DTO для лиги в турнирной таблице
 */
data class StandingLeagueDto(
    val id: Int?,
    val name: String?,
    val type: String?,
    val logo: String?
)

/**
 * DTO для страны в турнирной таблице
 */
data class StandingCountryDto(
    val id: Int?,
    val name: String?,
    val code: String?,
    val flag: String?
)

/**
 * DTO для статистики игр команды
 */
data class StandingGamesDto(
    val played: Int?,    // Всего игр
    val win: WinLossDto?, // Победы (home/away/total)
    val lose: WinLossDto? // Поражения (home/away/total)
)

/**
 * DTO для побед/поражений с разбивкой по дому/гостям
 */
data class WinLossDto(
    val home: Int?,
    val away: Int?,
    val total: Int?
)

/**
 * DTO для очков команды
 */
data class StandingPointsDto(
    val `for`: Int?,     // Набранные очки
    val against: Int?    // Пропущенные очки
)
