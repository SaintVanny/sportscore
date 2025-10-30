package com.example.livescore.data.remote.mappers

import com.example.livescore.data.remote.dto.apivolleyball.StandingDto
import com.example.livescore.data.remote.dto.apivolleyball.TeamStatisticsDto
import com.example.livescore.domain.models.*

/**
 * Мапперы для преобразования DTO волейбольных standings и team stats в domain модели
 */

/**
 * Преобразует DTO турнирной таблицы в domain модель
 *
 * @return VolleyballStandingModel с данными о позиции команды в таблице
 */
fun StandingDto.toVolleyballStandingModel(): VolleyballStandingModel {
    val teamId = team?.id ?: 0
    val teamName = team?.name ?: "Unknown Team"
    val teamLogo = team?.logo

    val gamesPlayed = games?.played ?: 0
    val wins = games?.win?.total ?: 0
    val losses = games?.lose?.total ?: 0

    val pointsFor = points?.`for` ?: 0
    val pointsAgainst = points?.against ?: 0
    val pointsDifference = pointsFor - pointsAgainst

    // Некоторые лиги используют систему очков, вычисляем их на основе побед
    // (обычно 3 очка за победу в волейболе, но это может варьироваться)
    val tablePoints = wins * 3

    return VolleyballStandingModel(
        position = position ?: 0,
        teamId = teamId,
        teamName = teamName,
        teamLogo = teamLogo,
        gamesPlayed = gamesPlayed,
        wins = wins,
        losses = losses,
        pointsFor = pointsFor,
        pointsAgainst = pointsAgainst,
        pointsDifference = pointsDifference,
        tablePoints = tablePoints
    )
}

/**
 * Преобразует список DTO standings в список domain моделей
 */
fun List<StandingDto>.toVolleyballStandingModels(): List<VolleyballStandingModel> {
    return this.map { it.toVolleyballStandingModel() }
}

/**
 * Преобразует DTO статистики команды в domain модель
 *
 * @return VolleyballTeamStatsModel с детальной статистикой команды
 */
fun TeamStatisticsDto.toVolleyballTeamStatsModel(): VolleyballTeamStatsModel {
    val teamId = team?.id ?: 0
    val teamName = team?.name ?: "Unknown Team"
    val teamLogo = team?.logo

    val leagueId = league?.id ?: 0
    val leagueName = league?.name ?: "Unknown League"
    val season = league?.season ?: "Unknown"

    // Статистика игр
    val gamesPlayedStats = GameStats(
        home = games?.played?.home ?: 0,
        away = games?.played?.away ?: 0,
        total = games?.played?.total ?: 0
    )

    val winsStats = GameStats(
        home = games?.wins?.home ?: 0,
        away = games?.wins?.away ?: 0,
        total = games?.wins?.total ?: 0
    )

    val lossesStats = GameStats(
        home = games?.loses?.home ?: 0,
        away = games?.loses?.away ?: 0,
        total = games?.loses?.total ?: 0
    )

    // Статистика очков
    val pointsForStats = PointStats(
        home = points?.`for`?.home ?: 0,
        away = points?.`for`?.away ?: 0,
        total = points?.`for`?.total ?: 0
    )

    val pointsAgainstStats = PointStats(
        home = points?.against?.home ?: 0,
        away = points?.against?.away ?: 0,
        total = points?.against?.total ?: 0
    )

    // Статистика сетов
    val setsForStats = SetStats(
        home = sets?.`for`?.home ?: 0,
        away = sets?.`for`?.away ?: 0,
        total = sets?.`for`?.total ?: 0
    )

    val setsAgainstStats = SetStats(
        home = sets?.against?.home ?: 0,
        away = sets?.against?.away ?: 0,
        total = sets?.against?.total ?: 0
    )

    return VolleyballTeamStatsModel(
        teamId = teamId,
        teamName = teamName,
        teamLogo = teamLogo,
        leagueId = leagueId,
        leagueName = leagueName,
        season = season,
        gamesPlayed = gamesPlayedStats,
        wins = winsStats,
        losses = lossesStats,
        pointsFor = pointsForStats,
        pointsAgainst = pointsAgainstStats,
        setsFor = setsForStats,
        setsAgainst = setsAgainstStats
    )
}
