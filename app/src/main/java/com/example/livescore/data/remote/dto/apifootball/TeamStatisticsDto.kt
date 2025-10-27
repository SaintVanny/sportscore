package com.example.livescore.data.remote.dto.apifootball

/**
 * Статистика одной команды в матче
 *
 * Содержит информацию о команде и массив статистических показателей
 */
data class TeamStatisticsDto(
    /**
     * Информация о команде (id, name, logo)
     */
    val team: TeamDto,

    /**
     * Массив статистических показателей
     * Каждый элемент содержит тип статистики (type) и значение (value)
     *
     * Примеры типов статистики:
     * - "Shots on Goal" - удары в створ
     * - "Shots off Goal" - удары мимо створа
     * - "Total Shots" - всего ударов
     * - "Blocked Shots" - заблокированные удары
     * - "Shots insidebox" - удары из штрафной
     * - "Shots outsidebox" - удары вне штрафной
     * - "Fouls" - фолы
     * - "Corner Kicks" - угловые
     * - "Offsides" - офсайды
     * - "Ball Possession" - владение мячом (в процентах, например "65%")
     * - "Yellow Cards" - желтые карточки
     * - "Red Cards" - красные карточки
     * - "Goalkeeper Saves" - сейвы вратаря
     * - "Total passes" - всего передач
     * - "Passes accurate" - точные передачи
     * - "Passes %" - процент точных передач
     */
    val statistics: List<StatisticDto>
)
