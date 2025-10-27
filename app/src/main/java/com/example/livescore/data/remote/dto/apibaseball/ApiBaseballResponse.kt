package com.example.livescore.data.remote.dto.apibaseball

/**
 * Корневой ответ от API-Baseball v1.0.9
 *
 * Стандартная структура всех endpoint'ов API-Sports:
 * {
 *   "get": "games",
 *   "parameters": {"date": "2023-08-26"},
 *   "errors": [],
 *   "results": 15,
 *   "response": [...]
 * }
 *
 * NOTE: errors может быть массивом [] при успехе или объектом {} при ошибке API
 */
data class ApiBaseballResponse(
    val get: String,                    // Название endpoint ("games")
    val parameters: Map<String, Any>,   // Параметры запроса
    val errors: Any?,                   // Ошибки ([] при успехе, {} при ошибке, null если отсутствует)
    val results: Int,                   // Количество результатов
    val response: List<GameResponse>    // Массив игр
)
