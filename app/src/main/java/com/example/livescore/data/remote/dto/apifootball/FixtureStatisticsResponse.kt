package com.example.livescore.data.remote.dto.apifootball

/**
 * Ответ API-Football v3 для endpoint /fixtures/statistics
 *
 * Содержит статистику матча для обеих команд
 *
 * Пример использования:
 * ```
 * val response = apiFootballApi.getFixtureStatistics(fixtureId = 12345)
 * val homeStats = response.response.firstOrNull { it.team.id == homeTeamId }
 * ```
 */
data class FixtureStatisticsResponse(
    /**
     * Массив статистики для каждой команды в матче
     * Обычно содержит 2 элемента (домашняя и гостевая команда)
     */
    val response: List<TeamStatisticsDto>
)
