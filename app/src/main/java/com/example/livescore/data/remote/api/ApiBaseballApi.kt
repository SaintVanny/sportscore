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

    /**
     * Получить детальную информацию о конкретной Baseball игре по ID
     *
     * GET /games?id={id}
     *
     * Возвращает полную информацию об игре включая:
     * - Базовые данные (дата, время, статус)
     * - Команды (домашняя и гостевая)
     * - Счёт по иннингам (если игра началась)
     * - Лига и страна
     *
     * @param id ID игры (например, 59647)
     * @return ApiBaseballResponse с одним элементом в массиве response
     *
     * Пример ответа:
     * {
     *   "get": "games",
     *   "parameters": {"id": "59647"},
     *   "results": 1,
     *   "response": [{
     *     "id": 59647,
     *     "date": "2023-08-26T23:00:00+00:00",
     *     "status": {"long": "Inning 5", "short": "IN5"},
     *     "teams": {...},
     *     "scores": {
     *       "home": {"innings": {"1": 0, "2": 1, ...}, "total": 5},
     *       "away": {"innings": {"1": 1, "2": 0, ...}, "total": 3}
     *     }
     *   }]
     * }
     *
     * Примечание: Используется для получения детальной информации о матче
     * в экране MatchDetails
     */
    @GET("games")
    suspend fun getGameById(
        @Query("id") id: Int
    ): ApiBaseballResponse
}
