package com.example.livescore.data.remote.dto.apifootball

/**
 * Один статистический показатель команды в матче
 *
 * API-Football возвращает разные типы значений в зависимости от статистики:
 * - Int для числовых показателей (голы, удары, карточки)
 * - String для процентов (владение мячом "65%", точность передач "85%")
 * - null если данные недоступны
 *
 * Примеры:
 * ```
 * StatisticDto(type = "Shots on Goal", value = 5)
 * StatisticDto(type = "Ball Possession", value = "65%")
 * StatisticDto(type = "Yellow Cards", value = null)  // еще не было карточек
 * ```
 */
data class StatisticDto(
    /**
     * Тип статистики
     *
     * Основные типы:
     * - "Shots on Goal" - удары в створ ворот
     * - "Shots off Goal" - удары мимо створа
     * - "Total Shots" - общее количество ударов
     * - "Blocked Shots" - заблокированные удары
     * - "Shots insidebox" - удары из штрафной площади
     * - "Shots outsidebox" - удары вне штрафной площади
     * - "Fouls" - фолы
     * - "Corner Kicks" - угловые удары
     * - "Offsides" - положения вне игры
     * - "Ball Possession" - владение мячом (значение в формате "XX%")
     * - "Yellow Cards" - желтые карточки
     * - "Red Cards" - красные карточки
     * - "Goalkeeper Saves" - сейвы вратаря
     * - "Total passes" - всего передач
     * - "Passes accurate" - точные передачи
     * - "Passes %" - процент точности передач
     */
    val type: String,

    /**
     * Значение статистики
     *
     * Может быть:
     * - Int (например, 5 ударов)
     * - String (например, "65%" для владения мячом)
     * - null (если данные недоступны)
     *
     * При маппинге в MatchStatistic нужно правильно обработать тип:
     * ```
     * val value = when (statisticDto.value) {
     *     is Int -> statisticDto.value
     *     is String -> statisticDto.value.removeSuffix("%").toIntOrNull() ?: 0
     *     else -> 0
     * }
     * ```
     */
    val value: Any?
)
