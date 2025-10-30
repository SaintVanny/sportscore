package com.example.livescore.data.remote.api

import com.example.livescore.data.remote.dto.apihockey.ApiHockeyResponse
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Retrofit интерфейс для работы с API-Hockey v1
 *
 * Base URL: https://v1.hockey.api-sports.io/
 * Документация: https://api-sports.io/documentation/hockey/v1
 *
 * ВАЖНО: Все запросы требуют наличия заголовка x-apisports-key
 * (добавляется автоматически через ApiHockeyInterceptor)
 */
interface ApiHockeyApi {

    /**
     * Получить хоккейные игры на определённую дату
     *
     * GET /games?date=YYYY-MM-DD
     *
     * Возвращает все игры (live и upcoming) на указанную дату
     * для всех хоккейных лиг (NHL, KHL, WHL, OHL, и т.д.)
     *
     * @param date Дата в формате YYYY-MM-DD (например, "2025-10-23")
     * @return ApiHockeyResponse с массивом GameResponse
     *
     * Пример ответа:
     * {
     *   "get": "games",
     *   "parameters": {"date": "2025-10-23"},
     *   "results": 76,
     *   "response": [...]
     * }
     */
    @GET("games")
    suspend fun getGamesByDate(
        @Query("date") date: String
    ): ApiHockeyResponse

    /**
     * Получить игры по лиге и сезону (опционально для будущего расширения)
     *
     * GET /games?league=57&season=2025
     *
     * @param leagueId ID лиги (например, 57 для NHL)
     * @param season Сезон (INTEGER: 2025)
     * @return ApiHockeyResponse с играми конкретной лиги
     */
    @GET("games")
    suspend fun getGamesByLeague(
        @Query("league") leagueId: Int,
        @Query("season") season: Int
    ): ApiHockeyResponse

    /**
     * Получить игры конкретной команды (опционально для будущего расширения)
     *
     * GET /games?team=675&season=2025
     *
     * @param teamId ID команды (например, 675 для Calgary Flames)
     * @param season Сезон (INTEGER: 2025)
     * @return ApiHockeyResponse с играми конкретной команды
     */
    @GET("games")
    suspend fun getGamesByTeam(
        @Query("team") teamId: Int,
        @Query("season") season: Int
    ): ApiHockeyResponse

    /**
     * Получить детальную информацию об игре по ID
     *
     * GET /games?id=8279
     *
     * Возвращает детальную информацию о конкретной хоккейной игре,
     * включая счёт по периодам, статус, команды и события
     *
     * @param gameId ID игры (например, 8279)
     * @return ApiHockeyResponse с одной игрой в массиве response
     *
     * Пример ответа:
     * {
     *   "get": "games",
     *   "parameters": {"id": "8279"},
     *   "results": 1,
     *   "response": [{
     *     "id": 8279,
     *     "date": "2020-01-15T00:00:00+00:00",
     *     "status": { "long": "Finished", "short": "FT" },
     *     "teams": { "home": {...}, "away": {...} },
     *     "scores": { "home": 3, "away": 2, "periods": {...} },
     *     "events": true
     *   }]
     * }
     */
    @GET("games")
    suspend fun getGameById(
        @Query("id") gameId: Int
    ): ApiHockeyResponse
}
