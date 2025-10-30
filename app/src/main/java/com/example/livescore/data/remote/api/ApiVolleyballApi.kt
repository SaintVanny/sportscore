package com.example.livescore.data.remote.api

import com.example.livescore.data.remote.dto.apivolleyball.ApiVolleyballResponse
import com.example.livescore.data.remote.dto.apivolleyball.ApiVolleyballStandingsResponse
import com.example.livescore.data.remote.dto.apivolleyball.ApiVolleyballTeamStatsResponse
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Retrofit интерфейс для работы с API-Volleyball v1.0.1
 *
 * Base URL: https://v1.volleyball.api-sports.io/
 * Документация: https://api-sports.io/documentation/volleyball/v1
 *
 * ВАЖНО: Все запросы требуют наличия заголовка x-apisports-key
 * (добавляется автоматически через ApiVolleyballInterceptor)
 */
interface ApiVolleyballApi {

    /**
     * Получить волейбольные игры на определённую дату
     *
     * GET /games?date=YYYY-MM-DD
     *
     * Возвращает все игры (live и upcoming) на указанную дату
     * для всех волейбольных лиг и турниров
     *
     * @param date Дата в формате YYYY-MM-DD (например, "2025-10-26")
     * @param timezone Временная зона (опционально, по умолчанию "UTC")
     * @return ApiVolleyballResponse с массивом GameResponse
     *
     * Пример ответа:
     * {
     *   "get": "games",
     *   "parameters": {"date": "2025-10-26"},
     *   "results": 15,
     *   "response": [...]
     * }
     */
    @GET("games")
    suspend fun getGamesByDate(
        @Query("date") date: String,
        @Query("timezone") timezone: String = "UTC"
    ): ApiVolleyballResponse

    /**
     * Получить игры по лиге и сезону (опционально для будущего расширения)
     *
     * GET /games?league=3&season=2021
     *
     * @param leagueId ID лиги (например, 3 для Liga Women)
     * @param season Сезон (STRING: "2021")
     * @return ApiVolleyballResponse с играми конкретной лиги
     */
    @GET("games")
    suspend fun getGamesByLeague(
        @Query("league") leagueId: Int,
        @Query("season") season: String
    ): ApiVolleyballResponse

    /**
     * Получить игры конкретной команды (опционально для будущего расширения)
     *
     * GET /games?team=119&season=2021
     *
     * @param teamId ID команды (например, 119 для Brazil National Team)
     * @param season Сезон (STRING: "2021")
     * @return ApiVolleyballResponse с играми конкретной команды
     */
    @GET("games")
    suspend fun getGamesByTeam(
        @Query("team") teamId: Int,
        @Query("season") season: String
    ): ApiVolleyballResponse

    /**
     * Получить конкретную игру по ID (для экрана деталей матча)
     *
     * GET /games?id=8279
     *
     * @param gameId ID игры
     * @return ApiVolleyballResponse с одной игрой
     */
    @GET("games")
    suspend fun getGameById(
        @Query("id") gameId: Int
    ): ApiVolleyballResponse

    /**
     * Получить историю личных встреч двух команд (Head-to-Head)
     *
     * GET /games/h2h?h2h=teamId1-teamId2
     *
     * Возвращает список предыдущих матчей между двумя командами
     *
     * @param h2h Строка формата "teamId1-teamId2" (например, "119-120")
     * @return ApiVolleyballResponse с историей встреч
     *
     * Пример ответа содержит список GameResponse с предыдущими матчами команд
     */
    @GET("games/h2h")
    suspend fun getHeadToHead(
        @Query("h2h") h2h: String
    ): ApiVolleyballResponse

    /**
     * Получить турнирную таблицу лиги/турнира
     *
     * GET /standings?league=3&season=2021
     *
     * Возвращает турнирную таблицу для указанной лиги и сезона
     *
     * @param league ID лиги (integer)
     * @param season Сезон (4 символа, например "2021")
     * @return ApiVolleyballStandingsResponse с турнирной таблицей
     *
     * Пример структуры ответа:
     * {
     *   "get": "standings",
     *   "parameters": {"league": "3", "season": "2021"},
     *   "results": 1,
     *   "response": [...]
     * }
     */
    @GET("standings")
    suspend fun getStandings(
        @Query("league") league: Int,
        @Query("season") season: String
    ): ApiVolleyballStandingsResponse

    /**
     * Получить статистику команды в лиге за сезон
     *
     * GET /teams/statistics?league=3&season=2021&team=119
     *
     * Возвращает детальную статистику команды в конкретной лиге/сезоне
     *
     * @param league ID лиги (integer)
     * @param season Сезон (4 символа, например "2021")
     * @param team ID команды (integer)
     * @return ApiVolleyballTeamStatsResponse со статистикой команды
     *
     * Включает данные о сыгранных матчах, победах, поражениях,
     * сетах, очках и другую статистику
     */
    @GET("teams/statistics")
    suspend fun getTeamStatistics(
        @Query("league") league: Int,
        @Query("season") season: String,
        @Query("team") team: Int
    ): ApiVolleyballTeamStatsResponse
}
