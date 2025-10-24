package com.example.livescore.data.remote.dto.apihockey

/**
 * Информация о хоккейной лиге
 *
 * ВАЖНО: season в Hockey API - это INTEGER (2025), а не STRING ("2025-2026" как в Basketball)
 */
data class HockeyLeagueDto(
    val id: Int,        // Уникальный ID лиги (например, 57 для NHL)
    val name: String,   // Название лиги ("NHL", "KHL", "WHL", etc.)
    val type: String,   // Тип: "League" или "Cup"
    val logo: String?,  // URL логотипа лиги (может быть null)
    val season: Int     // Сезон как INTEGER: 2025 (не "2025-2026"!)
)
