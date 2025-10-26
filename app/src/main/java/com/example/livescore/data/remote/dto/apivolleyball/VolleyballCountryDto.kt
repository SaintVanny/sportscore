package com.example.livescore.data.remote.dto.apivolleyball

/**
 * Информация о стране в волейболе
 *
 * Пример:
 * {
 *   "id": 51,
 *   "name": "Brazil",
 *   "code": "BR",
 *   "flag": "https://media.api-sports.io/flags/br.svg"
 * }
 */
data class VolleyballCountryDto(
    val id: Int?,           // ID страны (может быть null для международных турниров)
    val name: String?,      // Название страны
    val code: String?,      // Код страны (например, "BR", "US")
    val flag: String?       // URL флага страны
)
