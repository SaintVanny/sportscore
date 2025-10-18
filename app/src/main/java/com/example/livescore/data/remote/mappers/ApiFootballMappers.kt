package com.example.livescore.data.remote.mappers

import com.example.livescore.data.remote.dto.apifootball.FixtureResponse
import com.example.livescore.data.remote.dto.matches.*
import com.example.livescore.domain.models.DataModel

/**
 * Мапперы для конвертации DTO из API-Football v3 в существующие модели приложения
 *
 * FixtureResponse (API-Football) → DataModel (domain модель приложения)
 */

/**
 * Конвертировать FixtureResponse в DataModel
 *
 * Маппинг полей:
 * - fixture.id → match_id
 * - fixture.date → match_start
 * - fixture.status → status/status_code
 * - teams.home/away → home_team/away_team
 * - goals.home/away → stats.home_score/away_score
 * - league → league_id
 * - и т.д.
 */
fun FixtureResponse.toDataModel(): DataModel {
    return DataModel(
        match_id = fixture.id,
        match_start = fixture.date,
        match_start_iso = fixture.date, // API-Football уже возвращает ISO формат
        status = fixture.status.long,
        status_code = mapStatusToCode(fixture.status.short),
        minute = fixture.status.elapsed?.toString() ?: "",

        // Маппинг команд
        home_team = teams.home.toHomeTeam(),
        away_team = teams.away.toAwayTeam(),

        // Маппинг счёта
        stats = Stats(
            home_score = goals.home ?: 0,
            away_score = goals.away ?: 0,
            ht_score = score.halftime.let { "${it.home ?: 0}-${it.away ?: 0}" },
            ft_score = score.fulltime.let {
                if (it.home != null && it.away != null) "${it.home}-${it.away}" else ""
            },
            et_score = score.extratime.let {
                if (it.home != null && it.away != null) "${it.home}-${it.away}" else ""
            },
            ps_score = score.penalty.let {
                if (it.home != null && it.away != null) "${it.home}-${it.away}" else ""
            }
        ),

        // Маппинг лиги и сезона
        league_id = league.id,
        season_id = league.season,

        // Маппинг раунда
        round = Round(
            round_id = 0, // API-Football не возвращает round_id, используем 0
            name = league.round ?: "Unknown Round",
            is_current = true
        ),

        // Маппинг стадии
        stage = Stage(
            stage_id = 0, // API-Football не возвращает stage_id, используем 0
            name = "Regular Season" // Упрощённо, можно улучшить парсингом round
        ),

        // Маппинг стадиона
        venue = fixture.venue?.let {
            Venue(
                venue_id = it.id ?: 0,
                name = it.name ?: "Unknown Venue",
                city = it.city ?: "",
                capacity = 0, // API-Football в fixtures не возвращает capacity
                country_id = 0
            )
        },

        // Группа
        group = null, // API-Football в fixtures не возвращает группу

        // Судья
        referee_id = fixture.referee ?: "Unknown"
    )
}

/**
 * Маппинг короткого статуса в числовой код
 *
 * API-Football возвращает короткие коды: NS, 1H, HT, 2H, ET, P, FT, и т.д.
 * Мапим их в коды, которые понимает приложение:
 * - 1 = Not Started (NS)
 * - 2 = In Play (1H, 2H, HT, ET)
 * - 3 = Finished (FT, AET, PEN)
 */
private fun mapStatusToCode(shortStatus: String): Int {
    return when (shortStatus.uppercase()) {
        "TBD", "NS" -> 1                           // To Be Defined, Not Started
        "1H", "HT", "2H", "ET", "BT", "P" -> 2     // In Play: First Half, Half Time, Second Half, Extra Time, Break Time, Penalty
        "FT", "AET", "PEN" -> 3                    // Finished: Full Time, After Extra Time, Penalties
        "SUSP", "INT", "PST", "CANC", "ABD" -> 4   // Suspended, Interrupted, Postponed, Cancelled, Abandoned
        "AWD", "WO" -> 5                           // Awarded (technical win), Walkover
        "LIVE" -> 2                                // Live (общий статус)
        else -> 1                                  // По умолчанию - Not Started
    }
}

/**
 * Конвертировать TeamDto в HomeTeam
 */
private fun com.example.livescore.data.remote.dto.apifootball.TeamDto.toHomeTeam(): HomeTeam {
    return HomeTeam(
        team_id = id,
        name = name,
        common_name = name, // API-Football не разделяет name и common_name
        short_code = name.take(3).uppercase(), // Генерируем short_code из названия
        logo = logo ?: "",
        country = Country(
            country_id = 0, // API-Football не возвращает country_id в teams
            name = "", // Название страны есть в league, но не в teams
            country_code = "",
            continent = ""
        )
    )
}

/**
 * Конвертировать TeamDto в AwayTeam
 */
private fun com.example.livescore.data.remote.dto.apifootball.TeamDto.toAwayTeam(): AwayTeam {
    return AwayTeam(
        team_id = id,
        name = name,
        common_name = name,
        short_code = name.take(3).uppercase(),
        logo = logo,
        country = Country(
            country_id = 0,
            name = "",
            country_code = "",
            continent = ""
        )
    )
}
