package com.example.livescore.data.remote.api

import com.example.livescore.data.remote.dto.apifootball.ApiFootballResponse
import com.example.livescore.data.remote.dto.apifootball.FixtureEventsResponse
import com.example.livescore.data.remote.dto.apifootball.FixtureLineupsResponse
import com.example.livescore.data.remote.dto.apifootball.FixtureStatisticsResponse
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * API интерфейс для API-Football v3
 *
 * Содержит методы для получения:
 * - Списка матчей (live, upcoming, по дате)
 * - Детальной информации о матче (статистика, события, составы)
 *
 * Base URL: https://v3.football.api-sports.io/
 * Заголовок x-apisports-key добавляется автоматически через ApiFootballInterceptor
 */
interface ApiFootballApi {

    // === Список матчей ===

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

    /**
     * Получить информацию о конкретном матче по ID
     *
     * Возвращает полную информацию о матче:
     * - Основная информация (дата, время, стадион, статус)
     * - Команды (домашняя, гостевая) с ID, названиями и логотипами
     * - Счёт (текущий, по таймам)
     * - Лига/турнир
     *
     * @param id ID матча (fixture ID)
     * @return Ответ с информацией о матче
     *
     * Endpoint: GET /fixtures?id={id}
     *
     * Используется для получения базовой информации о матче,
     * включая team_id для корректного отображения событий
     */
    @GET("fixtures")
    suspend fun getFixture(
        @Query("id") id: Int
    ): ApiFootballResponse

    // === Детальная информация о матче ===

    /**
     * Получить статистику матча
     *
     * Возвращает детальную статистику для обеих команд:
     * - Удары (в створ, мимо створа, всего, заблокированные)
     * - Владение мячом (в процентах)
     * - Передачи (всего, точные, процент точности)
     * - Фолы, угловые, офсайды
     * - Карточки (жёлтые, красные)
     * - Сейвы вратаря
     *
     * @param id ID матча (fixture ID)
     * @return Ответ с массивом статистики для каждой команды
     *
     * Endpoint: GET /fixtures/statistics?fixture={id}
     *
     * Примечание: Статистика доступна только для матчей в статусе "Live" или "Finished"
     */
    @GET("fixtures/statistics")
    suspend fun getFixtureStatistics(
        @Query("fixture") id: Int
    ): FixtureStatisticsResponse

    /**
     * Получить события матча
     *
     * Возвращает все события матча в хронологическом порядке:
     * - Голы (обычные, пенальти, автоголы)
     * - Карточки (жёлтые, красные)
     * - Замены игроков
     * - Пропущенные пенальти
     * - VAR решения
     *
     * Каждое событие содержит:
     * - Время (минута + доп. время)
     * - Команда
     * - Игрок (основной)
     * - Ассистент (для голов) или игрок на замену
     *
     * @param id ID матча (fixture ID)
     * @return Ответ с массивом событий матча
     *
     * Endpoint: GET /fixtures/events?fixture={id}
     *
     * Примечание: События доступны только для матчей в статусе "Live" или "Finished"
     */
    @GET("fixtures/events")
    suspend fun getFixtureEvents(
        @Query("fixture") id: Int
    ): FixtureEventsResponse

    /**
     * Получить составы команд
     *
     * Возвращает стартовые составы и запасных для обеих команд:
     * - Тренер команды
     * - Схема расстановки (например, "4-3-3", "4-4-2")
     * - Основной состав (11 игроков) с позициями на поле
     * - Запасные игроки
     *
     * Для каждого игрока:
     * - Имя, номер, позиция (G/D/M/F)
     * - Координаты на поле (grid: "X:Y")
     * - Фото
     *
     * @param id ID матча (fixture ID)
     * @return Ответ с массивом составов для каждой команды
     *
     * Endpoint: GET /fixtures/lineups?fixture={id}
     *
     * Примечание: Составы обычно доступны за 20-40 минут до начала матча
     */
    @GET("fixtures/lineups")
    suspend fun getFixtureLineups(
        @Query("fixture") id: Int
    ): FixtureLineupsResponse
}
