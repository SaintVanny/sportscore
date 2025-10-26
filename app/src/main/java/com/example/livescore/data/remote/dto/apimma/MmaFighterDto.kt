package com.example.livescore.data.remote.dto.apimma

/**
 * Данные бойца MMA
 *
 * Пример:
 * {
 *   "id": 691,
 *   "name": "Khabib Nurmagomedov",
 *   "logo": "https://media.api-sports.io/mma/fighters/691.png"
 * }
 */
data class MmaFighterDto(
    val id: Int,        // Уникальный ID бойца
    val name: String,   // Полное имя бойца
    val logo: String?   // URL изображения бойца (может быть null)
)
