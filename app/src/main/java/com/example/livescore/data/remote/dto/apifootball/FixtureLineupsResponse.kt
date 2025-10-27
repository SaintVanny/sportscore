package com.example.livescore.data.remote.dto.apifootball

/**
 * Ответ API-Football v3 для endpoint /fixtures/lineups
 *
 * Содержит составы обеих команд для матча
 *
 * Составы становятся доступны за 20-40 минут до начала матча (для большинства соревнований).
 * Для некоторых соревнований составы появляются только после матча.
 *
 * Пример использования:
 * ```
 * val response = apiFootballApi.getFixtureLineups(fixtureId = 12345)
 * val homeLineup = response.response.firstOrNull { it.team.id == homeTeamId }
 * val formation = homeLineup?.formation  // например, "4-3-3"
 * val startingXI = homeLineup?.startXI   // стартовый состав (11 игроков)
 * val substitutes = homeLineup?.substitutes  // запасные игроки
 * ```
 */
data class FixtureLineupsResponse(
    /**
     * Массив составов для каждой команды
     * Обычно содержит 2 элемента (домашняя и гостевая команда)
     */
    val response: List<TeamLineupDto>
)
