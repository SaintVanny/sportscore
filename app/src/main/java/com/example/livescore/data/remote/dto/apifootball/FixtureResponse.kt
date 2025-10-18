package com.example.livescore.data.remote.dto.apifootball

/**
 * Элемент массива response от API-Football
 *
 * Содержит всю информацию о матче: fixture, league, teams, goals, score, events
 */
data class FixtureResponse(
    val fixture: FixtureDto,        // Информация о матче
    val league: LeagueDto,          // Информация о лиге
    val teams: TeamsDto,            // Команды (home, away)
    val goals: GoalsDto,            // Голы
    val score: ScoreDto,            // Детальный счёт (halftime, fulltime, и т.д.)
    val events: List<EventDto>? = null  // События матча (голы, карточки) - nullable для upcoming
)
