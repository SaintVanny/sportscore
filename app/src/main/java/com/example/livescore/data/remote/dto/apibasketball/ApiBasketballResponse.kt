package com.example.livescore.data.remote.dto.apibasketball

/**
 * Главная обёртка ответа API-Basketball v1
 *
 * Все endpoints API-Basketball возвращают данные в таком формате
 */
data class ApiBasketballResponse(
    val get: String,                        // Название endpoint ("games", "leagues", и т.д.)
    val parameters: Map<String, Any>,       // Параметры запроса (может содержать различные типы)
    val errors: List<Any>,                  // Ошибки: пустой массив при успехе
    val results: Int,                       // Количество результатов
    val response: List<GameResponse>        // Массив игр
)