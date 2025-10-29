package com.example.livescore.data.remote.dto.apibasketball

/**
 * Главная обёртка ответа API-Basketball v1
 *
 * Все endpoints API-Basketball возвращают данные в таком формате
 *
 * NOTE: errors может быть массивом [] при успехе или объектом {} при ошибке API
 */
data class ApiBasketballResponse(
    val get: String,                        // Название endpoint ("games", "leagues", и т.д.)
    val parameters: Map<String, Any>,       // Параметры запроса (может содержать различные типы)
    val errors: Any?,                       // Ошибки ([] при успехе, {} при ошибке, null если отсутствует)
    val results: Int,                       // Количество результатов
    val response: List<GameResponse>        // Массив игр
)