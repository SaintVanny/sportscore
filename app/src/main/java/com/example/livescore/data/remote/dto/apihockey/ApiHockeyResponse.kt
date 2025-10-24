package com.example.livescore.data.remote.dto.apihockey

/**
 * Обёртка ответа от API-Hockey v1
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
data class ApiHockeyResponse(
    val get: String,                        // Название endpoint ("games", "leagues", etc.)
    val parameters: Map<String, Any>,       // Параметры запроса
    val errors: List<Any>,                  // Ошибки (пустой список если всё ок)
    val results: Int,                       // Количество результатов
    val response: List<GameResponse>        // Массив игр
)
