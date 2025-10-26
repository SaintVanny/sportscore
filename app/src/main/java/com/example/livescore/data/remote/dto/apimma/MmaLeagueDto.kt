package com.example.livescore.data.remote.dto.apimma

/**
 * Организация/промоушен MMA (UFC, Bellator, ONE Championship, PFL, etc.)
 *
 * В контексте MMA "league" означает промоушен/организацию,
 * которая организует бои.
 *
 * Пример:
 * {
 *   "id": 1,
 *   "name": "UFC",
 *   "logo": "https://media.api-sports.io/mma/leagues/1.png",
 *   "season": 2023
 * }
 */
data class MmaLeagueDto(
    val id: Int,         // Уникальный ID организации
    val name: String,    // Название: "UFC", "Bellator", "ONE Championship"
    val logo: String?,   // URL логотипа организации
    val season: Int?     // Сезон/год (может быть null)
)
