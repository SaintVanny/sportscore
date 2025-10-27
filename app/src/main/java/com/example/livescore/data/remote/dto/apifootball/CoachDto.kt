package com.example.livescore.data.remote.dto.apifootball

/**
 * Информация о тренере команды
 *
 * Используется в составах (lineups) для указания главного тренера
 *
 * Пример:
 * ```
 * CoachDto(
 *     id = 1,
 *     name = "Erik ten Hag",
 *     photo = "https://media.api-sports.io/football/coachs/1.png"
 * )
 * ```
 *
 * Для получения фото тренера используется URL:
 * https://media.api-sports.io/football/coachs/{coach_id}.png
 */
data class CoachDto(
    /**
     * Уникальный ID тренера в API-Football
     */
    val id: Int?,

    /**
     * Полное имя тренера
     *
     * Например: "Pep Guardiola", "Jürgen Klopp", "Carlo Ancelotti"
     */
    val name: String,

    /**
     * URL фотографии тренера
     *
     * Формат: https://media.api-sports.io/football/coachs/{id}.png
     *
     * Может быть null если фото недоступно
     */
    val photo: String?
)
