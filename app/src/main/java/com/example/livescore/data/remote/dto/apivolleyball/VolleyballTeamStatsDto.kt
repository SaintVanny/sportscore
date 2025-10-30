package com.example.livescore.data.remote.dto.apivolleyball

/**
 * DTO для ответа API Volleyball Team Statistics
 *
 * GET /teams/statistics?league=3&season=2021&team=119
 *
 * Структура ответа:
 * {
 *   "get": "teams/statistics",
 *   "parameters": {"league": "3", "season": "2021", "team": "119"},
 *   "results": 1,
 *   "response": {
 *     "team": {...},
 *     "league": {...},
 *     "games": {...},
 *     "points": {...},
 *     "sets": {...}
 *   }
 * }
 */
data class ApiVolleyballTeamStatsResponse(
    val get: String,
    val parameters: Map<String, Any>,
    val errors: Any?,
    val results: Int,
    val response: List<TeamStatisticsDto>  // API возвращает массив, не один объект
)

/**
 * DTO для статистики команды
 */
data class TeamStatisticsDto(
    val team: TeamStatsTeamDto?,      // Информация о команде
    val league: TeamStatsLeagueDto?,  // Информация о лиге
    val games: TeamStatsGamesDto?,    // Статистика игр
    val points: TeamStatsPointsDto?,  // Статистика очков
    val sets: TeamStatsSetsDto?       // Статистика сетов
)

/**
 * DTO для команды в статистике
 */
data class TeamStatsTeamDto(
    val id: Int?,
    val name: String?,
    val logo: String?
)

/**
 * DTO для лиги в статистике команды
 */
data class TeamStatsLeagueDto(
    val id: Int?,
    val name: String?,
    val type: String?,
    val logo: String?,
    val season: String?
)

/**
 * DTO для статистики игр
 */
data class TeamStatsGamesDto(
    val played: TeamStatsPlayedDto?,  // Сыгранные игры
    val wins: TeamStatsDetailDto?,    // Победы
    val loses: TeamStatsDetailDto?    // Поражения
)

/**
 * DTO для детальной статистики игр (home/away/total)
 */
data class TeamStatsPlayedDto(
    val home: Int?,
    val away: Int?,
    val total: Int?
)

/**
 * DTO для детальной статистики побед/поражений
 */
data class TeamStatsDetailDto(
    val home: Int?,
    val away: Int?,
    val total: Int?
)

/**
 * DTO для статистики очков
 */
data class TeamStatsPointsDto(
    val `for`: TeamStatsPointsDetailDto?,     // Набранные очки
    val against: TeamStatsPointsDetailDto?    // Пропущенные очки
)

/**
 * DTO для детальной статистики очков
 */
data class TeamStatsPointsDetailDto(
    val home: Int?,
    val away: Int?,
    val total: Int?
)

/**
 * DTO для статистики сетов
 */
data class TeamStatsSetsDto(
    val `for`: TeamStatsSetsDetailDto?,     // Выигранные сеты
    val against: TeamStatsSetsDetailDto?    // Проигранные сеты
)

/**
 * DTO для детальной статистики сетов
 */
data class TeamStatsSetsDetailDto(
    val home: Int?,
    val away: Int?,
    val total: Int?
)
