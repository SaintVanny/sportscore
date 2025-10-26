package com.example.livescore.data.remote.api

import com.example.livescore.data.remote.dto.apimma.ApiMmaResponse
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Retrofit интерфейс для работы с API-MMA v1.4.7
 *
 * Base URL: https://v1.mma.api-sports.io/
 * Документация: https://api-sports.io/documentation/mma/v1
 *
 * ВАЖНО: Все запросы требуют наличия заголовка x-apisports-key
 * (добавляется автоматически через ApiMmaInterceptor)
 *
 * Available Endpoints:
 * - GET /fights - Получить список боёв
 * - GET /fighters - Получить список бойцов
 * - GET /odds - Получить коэффициенты ставок
 * - GET /seasons - Получить доступные сезоны
 * - GET /categories - Получить весовые категории
 * - GET /teams - Получить команды/организации
 */
interface ApiMmaApi {

    /**
     * Получить MMA бои на определённую дату
     *
     * GET /fights?date=YYYY-MM-DD
     *
     * Возвращает все бои (live, upcoming, finished) на указанную дату
     * для всех организаций (UFC, Bellator, ONE Championship, PFL, и т.д.)
     *
     * @param date Дата в формате YYYY-MM-DD (например, "2023-08-26")
     * @return ApiMmaResponse с массивом FightResponse
     *
     * Пример ответа:
     * {
     *   "get": "fights",
     *   "parameters": {"date": "2023-08-26"},
     *   "results": 13,
     *   "response": [...]
     * }
     *
     * Примечание: Endpoint требует хотя бы один параметр (date, season, fighter, id)
     */
    @GET("fights")
    suspend fun getFightsByDate(
        @Query("date") date: String
    ): ApiMmaResponse

    /**
     * Получить бои по сезону (опционально для будущего расширения)
     *
     * GET /fights?season=2023
     *
     * Возвращает все бои указанного сезона (года).
     * Полезно для отображения календаря боёв на весь год.
     *
     * @param season Сезон (год): 2023, 2024, 2025
     * @return ApiMmaResponse с боями сезона
     *
     * ВНИМАНИЕ: Может вернуть большой объём данных (сотни боёв за год)
     */
    @GET("fights")
    suspend fun getFightsBySeason(
        @Query("season") season: Int
    ): ApiMmaResponse

    /**
     * Получить бои конкретного бойца (опционально для будущего расширения)
     *
     * GET /fights?fighter=691
     *
     * Возвращает все бои указанного бойца (прошлые и будущие).
     * Полезно для профиля бойца и истории его боёв.
     *
     * @param fighterId ID бойца (например, 691 для Khabib Nurmagomedov)
     * @return ApiMmaResponse с боями бойца
     */
    @GET("fights")
    suspend fun getFightsByFighter(
        @Query("fighter") fighterId: Int
    ): ApiMmaResponse

    /**
     * Получить конкретный бой по ID (опционально для будущего расширения)
     *
     * GET /fights?id=879
     *
     * Возвращает детали одного боя.
     * Полезно для экрана детальной информации о бое.
     *
     * @param fightId ID боя
     * @return ApiMmaResponse с одним боем
     */
    @GET("fights")
    suspend fun getFightById(
        @Query("id") fightId: Int
    ): ApiMmaResponse
}
