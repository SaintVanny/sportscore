package com.example.livescore.data.remote.api

import com.example.livescore.data.remote.dto.apivolleyball.ApiVolleyballResponse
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
}
