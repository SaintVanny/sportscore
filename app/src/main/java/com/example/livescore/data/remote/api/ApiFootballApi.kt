package com.example.livescore.data.remote.api

import com.example.livescore.data.remote.dto.apifootball.ApiFootballResponse
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * API интерфейс для API-Football v3
 *
 * Содержит методы для получения матчей (live, upcoming, и т.д.)
 * Base URL: https://v3.football.api-sports.io/
 * Заголовок x-apisports-key добавляется автоматически через ApiFootballInterceptor
 */
interface ApiFootballApi {

    /**
     * Получить все живые (текущие) матчи
     *
     * @param live Параметр для фильтрации live матчей (all = все live матчи)
     * @return Ответ с массивом живых матчей
     *
     * Endpoint: GET /fixtures?live=all
     */
    @GET("fixtures")
    suspend fun getLiveFixtures(
        @Query("live") live: String = "all"
    ): ApiFootballResponse

    /**
     * Получить матчи на определённую дату
     *
     * @param date Дата в формате YYYY-MM-DD (например, "2025-01-17")
     * @return Ответ с массивом матчей на указанную дату
     *
     * Endpoint: GET /fixtures?date=2025-01-17
     */
    @GET("fixtures")
    suspend fun getFixturesByDate(
        @Query("date") date: String
    ): ApiFootballResponse
}
