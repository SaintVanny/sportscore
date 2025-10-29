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
 *
 * NOTE: errors может быть массивом [] при успехе или объектом {} при ошибке API
 */
data class ApiHockeyResponse(
    val get: String,                        // Название endpoint ("games", "leagues", etc.)
    val parameters: Map<String, Any>,       // Параметры запроса
    val errors: Any?,                       // Ошибки ([] при успехе, {} при ошибке, null если отсутствует)
    val results: Int,                       // Количество результатов
    val response: List<GameResponse>        // Массив игр
)
