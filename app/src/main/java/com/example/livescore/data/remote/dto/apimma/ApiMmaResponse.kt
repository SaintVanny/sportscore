package com.example.livescore.data.remote.dto.apimma

/**
 * Корневой ответ от API-MMA v1.4.7
 *
 * Стандартная структура всех endpoint'ов API-Sports:
 * {
 *   "get": "fights",
 *   "parameters": {"date": "2023-08-26"},
 *   "errors": [],
 *   "results": 13,
 *   "response": [...]
 * }
 *
 * NOTE: errors может быть массивом [] при успехе или объектом {} при ошибке API
 */
data class ApiMmaResponse(
    val get: String,                    // Название endpoint ("fights")
    val parameters: Map<String, Any>,   // Параметры запроса
    val errors: Any?,                   // Ошибки ([] при успехе, {} при ошибке, null если отсутствует)
    val results: Int,                   // Количество результатов
    val response: List<FightResponse>   // Массив боёв
)
