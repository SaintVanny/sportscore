package com.example.livescore.data.remote.dto.apifootball

/**
 * Базовая информация об игроке в составе
 *
 * Содержит основные данные игрока: id, имя, номер, позицию, фото
 *
 * Пример:
 * ```
 * PlayerLineupDto(
 *     id = 154,
 *     name = "Cristiano Ronaldo",
 *     number = 7,
 *     pos = "F",
 *     photo = "https://media.api-sports.io/football/players/154.png"
 * )
 * ```
 */
data class PlayerLineupDto(
    /**
     * Уникальный ID игрока в API-Football
     */
    val id: Int,

    /**
     * Полное имя игрока
     *
     * Обычно в формате "Имя Фамилия" или просто известное имя
     * Например: "Cristiano Ronaldo", "Neymar", "Mohamed Salah"
     */
    val name: String,

    /**
     * Номер игрока на футболке
     *
     * Обычно от 1 до 99
     * - Вратари обычно носят 1, 13, 25
     * - Полевые игроки: от 2 до 99
     */
    val number: Int,

    /**
     * Позиция игрока (однобуквенное обозначение)
     *
     * Возможные значения:
     * - "G" (Goalkeeper) - вратарь
     * - "D" (Defender) - защитник
     * - "M" (Midfielder) - полузащитник
     * - "F" (Forward) - нападающий
     *
     * Это общая позиция, более точная позиция определяется через grid
     */
    val pos: String,

    /**
     * URL фотографии игрока
     *
     * Формат: https://media.api-sports.io/football/players/{id}.png
     *
     * Может быть null если фото недоступно
     */
    val photo: String?
)
