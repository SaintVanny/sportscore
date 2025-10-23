package com.example.livescore.data.remote.api

import com.example.livescore.data.remote.dto.apibasketball.ApiBasketballResponse
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * API интерфейс для API-Basketball v1
 *
 * Содержит методы для получения игр (live, upcoming, и т.д.)
 * Base URL: https://v1.basketball.api-sports.io/
 * Заголовок x-apisports-key добавляется автоматически через ApiBasketballInterceptor
 */
interface ApiBasketballApi {

    /**
     * Получить игры на определённую дату
     *
     * @param date Дата в формате YYYY-MM-DD (например, "2025-10-23")
     * @return Ответ с массивом игр на указанную дату
     *
     * Endpoint: GET /games?date=2025-10-23
     */
    @GET("games")
    suspend fun getGamesByDate(
        @Query("date") date: String
    ): ApiBasketballResponse

    /**
     * Получить игры по лиге и сезону (опционально, для будущего использования)
     *
     * @param leagueId ID лиги (например, 12 для NBA)
     * @param season Сезон в формате YYYY-YYYY (например, "2019-2020")
     * @return Ответ с массивом игр для указанной лиги и сезона
     *
     * Endpoint: GET /games?league=12&season=2019-2020
     */
    @GET("games")
    suspend fun getGamesByLeague(
        @Query("league") leagueId: Int,
        @Query("season") season: String
    ): ApiBasketballResponse

    /**
     * Получить игры для конкретной команды (опционально, для будущего использования)
     *
     * @param teamId ID команды
     * @param season Сезон в формате YYYY-YYYY
     * @return Ответ с массивом игр для указанной команды
     *
     * Endpoint: GET /games?team=134&season=2019-2020
     */
    @GET("games")
    suspend fun getGamesByTeam(
        @Query("team") teamId: Int,
        @Query("season") season: String
    ): ApiBasketballResponse
}