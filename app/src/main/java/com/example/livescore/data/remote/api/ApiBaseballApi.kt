package com.example.livescore.data.remote.api

import com.example.livescore.data.remote.dto.apibaseball.ApiBaseballResponse
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Retrofit интерфейс для работы с API-Baseball v1.0.9
 *
 * Base URL: https://v1.baseball.api-sports.io/
 * Документация: https://api-sports.io/documentation/baseball/v1
 *
 * ВАЖНО: Все запросы требуют наличия заголовка x-apisports-key
 * (добавляется автоматически через ApiBaseballInterceptor)
 *
 * Available Endpoints:
 * - GET /games - Получить список игр (матчей)
 * - GET /teams - Получить список команд
 * - GET /standings - Получить турнирную таблицу
 * - GET /odds - Получить коэффициенты ставок
 * - GET /seasons - Получить доступные сезоны
 * - GET /leagues - Получить лиги
 */
interface ApiBaseballApi {

    /**
     * Получить Baseball игры на определённую дату
     *
     * GET /games?date=YYYY-MM-DD
     *
     * Возвращает все игры (live, upcoming, finished) на указанную дату
     * для всех лиг (MLB, NPB, KBO, и т.д.)
     *
     * @param date Дата в формате YYYY-MM-DD (например, "2023-08-26")
     * @return ApiBaseballResponse с массивом GameResponse
     *
     * Пример ответа:
     * {
     *   "get": "games",
     *   "parameters": {"date": "2023-08-26"},
     *   "results": 15,
     *   "response": [...]
     * }
     *
     * Примечание: Endpoint требует хотя бы один параметр (date, league, season, team, id)
     */
    @GET("games")
    suspend fun getGamesByDate(
        @Query("date") date: String
    ): ApiBaseballResponse
}
