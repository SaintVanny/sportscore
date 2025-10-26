package com.example.livescore.data.remote.dto.apivolleyball

/**
 * Обёртка ответа от API-Volleyball v1.0.1
 *
 * Стандартная структура ответа API-Sports:
 * {
 *   "get": "games",
 *   "parameters": {...},
 *   "errors": [],
 *   "results": 76,
 *   "response": [...]
 * }
 */
data class ApiVolleyballResponse(
    val get: String,                        // Название endpoint ("games", "leagues", etc.)
    val parameters: Map<String, Any>,       // Параметры запроса
    val errors: Any?,                       // Ошибки (может быть List, Map или null)
    val results: Int,                       // Количество результатов
    val response: List<GameResponse>        // Массив игр
)
