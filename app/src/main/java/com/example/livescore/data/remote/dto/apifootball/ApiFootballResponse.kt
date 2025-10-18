package com.example.livescore.data.remote.dto.apifootball

/**
 * Главная обёртка ответа API-Football v3
 *
 * Все endpoints API-Football возвращают данные в таком формате
 */
data class ApiFootballResponse(
    val get: String,                // Название endpoint ("fixtures", "leagues", и т.д.)
    val parameters: Map<String, String>,  // Параметры запроса
    val errors: Any? = null,        // Ошибки: [] при успехе, {field: message} при ошибке
    val results: Int,               // Количество результатов
    val paging: PagingDto,          // Информация о пагинации
    val response: List<FixtureResponse>  // Массив матчей
)

/**
 * Информация о пагинации
 */
data class PagingDto(
    val current: Int,  // Текущая страница
    val total: Int     // Всего страниц
)
