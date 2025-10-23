package com.example.livescore.data.remote.mappers

import com.example.livescore.data.remote.dto.apibasketball.BasketballCountryDto
import com.example.livescore.data.remote.dto.apibasketball.BasketballTeamDto
import com.example.livescore.data.remote.dto.apibasketball.GameResponse
import com.example.livescore.data.remote.dto.apibasketball.ScoreDetailDto
import com.example.livescore.data.remote.dto.matches.*
import com.example.livescore.domain.models.DataModel

/**
 * Мапперы для конвертации DTO из API-Basketball v1 в существующие модели приложения
 *
 * GameResponse (API-Basketball) → DataModel (domain модель приложения)
 */

/**
 * Конвертировать GameResponse в DataModel
 *
 * Маппинг полей:
 * - id → match_id
 * - date → match_start_iso
 * - status → status/status_code
 * - teams.home/away → home_team/away_team
 * - scores.home/away.total → stats.home_score/away_score
 * - league → league_id
 * - и т.д.
 */
fun GameResponse.toDataModel(): DataModel {
    return DataModel(
        match_id = id,
        match_start = date,  // Используем ISO формат напрямую
        match_start_iso = date,  // API-Basketball уже возвращает ISO формат
        status = status.long,
        status_code = mapBasketballStatusToCode(status.short),
        minute = extractMinuteFromStatus(status.short),

        // Маппинг команд
        home_team = teams.home.toHomeTeam(country),
        away_team = teams.away.toAwayTeam(country),

        // Маппинг счёта
        stats = Stats(
            home_score = scores.home.total ?: 0,
            away_score = scores.away.total ?: 0,
            ht_score = formatHalfTimeScore(scores.home, scores.away),
            ft_score = if (status.short == "FT" || status.short == "AOT") {
                "${scores.home.total ?: 0}-${scores.away.total ?: 0}"
            } else {
                ""
            },
            et_score = if (scores.home.over_time != null && scores.away.over_time != null) {
                "${scores.home.over_time}-${scores.away.over_time}"
            } else {
                ""
            },
            ps_score = ""  // Basketball не имеет пенальти, оставляем пустым
        ),

        // Маппинг лиги и сезона
        league_id = league.id,
        season_id = league.season?.substringBefore("-")?.toIntOrNull() ?: 0,  // "2019-2020" → 2019

        // Маппинг раунда (для баскетбола используем week, если есть)
        round = week?.let {
            Round(
                round_id = 0,
                name = "Week $it",
                is_current = true
            )
        },

        // Маппинг стадии
        stage = stage?.let {
            Stage(
                stage_id = 0,
                name = it
            )
        },

        // Маппинг стадиона (venue возвращается как строка с названием)
        venue = venue?.let { venueName ->
            Venue(
                venue_id = 0,  // API-Basketball не возвращает venue_id
                name = venueName,
                city = "",  // API-Basketball не возвращает город в games endpoint
                capacity = 0,  // API-Basketball не возвращает capacity
                country_id = country.id ?: 0
            )
        },

        // Группа
        group = null,  // API-Basketball в games не возвращает группу

        // Судья
        referee_id = null  // API-Basketball в games не возвращает судью
    )
}

/**
 * Маппинг Basketball статусов в числовые коды
 *
 * API-Basketball возвращает короткие коды:
 * - NS = Not Started
 * - Q1, Q2, Q3, Q4 = четверти (в процессе)
 * - HT = Halftime
 * - OT = Overtime
 * - BT = Break Time
 * - FT = Full Time (завершена)
 * - AOT = After Overtime (завершена после овертайма)
 * - POST = Postponed
 * - CANC = Cancelled
 * - SUSP = Suspended
 * - ABD = Abandoned
 * - AWD = Awarded
 *
 * Мапим их в коды:
 * - 1 = Not Started (NS)
 * - 2 = In Play (Q1, Q2, Q3, Q4, HT, BT, OT)
 * - 3 = Finished (FT, AOT)
 * - 4 = Postponed/Cancelled/Suspended/Abandoned
 * - 5 = Awarded
 */
private fun mapBasketballStatusToCode(shortStatus: String): Int {
    return when (shortStatus.uppercase()) {
        "NS" -> 1                                         // Not Started
        "Q1", "Q2", "Q3", "Q4", "HT", "BT", "OT" -> 2    // In Play
        "FT", "AOT" -> 3                                  // Finished
        "POST", "CANC", "SUSP", "ABD" -> 4                // Postponed/Cancelled/Suspended
        "AWD" -> 5                                        // Awarded
        else -> 1                                         // По умолчанию - Not Started
    }
}

/**
 * Извлечь текущую минуту/период из статуса
 *
 * Для Basketball возвращаем номер четверти или специальный статус (HT, OT)
 */
private fun extractMinuteFromStatus(statusShort: String): Any {
    return when (statusShort.uppercase()) {
        "Q1" -> "Q1"
        "Q2" -> "Q2"
        "Q3" -> "Q3"
        "Q4" -> "Q4"
        "HT" -> "HT"
        "OT" -> "OT"
        "BT" -> "Break"
        else -> ""
    }
}

/**
 * Форматировать счет на полувремя (после 2-й четверти)
 *
 * Для Basketball halftime = сумма 1-й и 2-й четверти
 */
private fun formatHalfTimeScore(homeScore: ScoreDetailDto, awayScore: ScoreDetailDto): String {
    val homeQ1 = homeScore.quarter_1 ?: 0
    val homeQ2 = homeScore.quarter_2 ?: 0
    val awayQ1 = awayScore.quarter_1 ?: 0
    val awayQ2 = awayScore.quarter_2 ?: 0

    // Если есть данные по 2-й четверти, считаем halftime
    return if (homeScore.quarter_2 != null && awayScore.quarter_2 != null) {
        "${homeQ1 + homeQ2}-${awayQ1 + awayQ2}"
    } else {
        "0-0"
    }
}

/**
 * Конвертировать BasketballTeamDto в HomeTeam
 */
private fun BasketballTeamDto.toHomeTeam(country: BasketballCountryDto): HomeTeam {
    return HomeTeam(
        team_id = id,
        name = name,
        common_name = name,  // API-Basketball не разделяет name и common_name
        short_code = name.take(3).uppercase(),  // Генерируем short_code из названия
        logo = logo ?: "",
        country = Country(
            country_id = country.id ?: 0,
            name = country.name ?: "",
            country_code = country.code ?: "",
            continent = ""  // API-Basketball не возвращает continent
        )
    )
}

/**
 * Конвертировать BasketballTeamDto в AwayTeam
 */
private fun BasketballTeamDto.toAwayTeam(country: BasketballCountryDto): AwayTeam {
    return AwayTeam(
        team_id = id,
        name = name,
        common_name = name,
        short_code = name.take(3).uppercase(),
        logo = logo,
        country = Country(
            country_id = country.id ?: 0,
            name = country.name ?: "",
            country_code = country.code ?: "",
            continent = ""
        )
    )
}