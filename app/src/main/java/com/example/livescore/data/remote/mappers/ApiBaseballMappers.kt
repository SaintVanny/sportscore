package com.example.livescore.data.remote.mappers

import com.example.livescore.data.remote.dto.apibaseball.GameResponse
import com.example.livescore.data.remote.dto.apibaseball.BaseballCountryDto
import com.example.livescore.data.remote.dto.apibaseball.BaseballTeamDto
import com.example.livescore.data.remote.dto.matches.*
import com.example.livescore.domain.models.DataModel

/**
 * Мапперы для конвертации DTO из API-Baseball v1.0.9 в существующие модели приложения
 *
 * GameResponse (API-Baseball) → DataModel (domain модель приложения)
 *
 * КЛЮЧЕВЫЕ ОСОБЕННОСТИ МАППИНГА:
 * 1. Маппинг команд (teams) на "teams" (home_team/away_team)
 * 2. Маппинг статусов Baseball (NS, IN1-IN9, FT, POST, CANC) на status_code
 * 3. Обработка счёта Baseball (runs - может быть null для upcoming игр)
 * 4. Извлечение информации о текущем иннинге из status.timer
 */

/**
 * Конвертировать GameResponse (Baseball) в DataModel
 *
 * Маппинг полей:
 * - id → match_id
 * - date → match_start_iso
 * - status.short → status_code (NS→1, IN1-IN9→2, FT→3, POST/CANC/INTR/ABD→4)
 * - scores.home/away → stats.home_score/away_score
 * - teams.home/away → home_team/away_team
 * - league.season → season_id (год сезона)
 */
fun GameResponse.toDataModel(): DataModel {
    return DataModel(
        match_id = id,
        match_start = date,  // ISO формат: "2023-08-26T23:00:00+00:00"
        match_start_iso = date,
        status = status.long,  // "Not Started", "In Progress", "Finished"
        status_code = mapBaseballStatusToCode(status.short),
        minute = extractInningInfo(status.short, status.timer),

        // Маппинг команд на home_team/away_team
        home_team = teams.home.toHomeTeam(country),
        away_team = teams.away.toAwayTeam(country),

        // Маппинг счёта (может быть null для upcoming игр)
        stats = Stats(
            home_score = scores?.home?.total ?: 0,  // Runs (total) или 0
            away_score = scores?.away?.total ?: 0,  // Runs (total) или 0
            ht_score = "",  // Baseball не использует концепцию "half-time"
            ft_score = if (status.short == "FT") {
                "${scores?.home?.total ?: 0}-${scores?.away?.total ?: 0}"
            } else {
                ""
            },
            et_score = "",  // Не применимо для Baseball
            ps_score = ""   // Не применимо для Baseball
        ),

        // Маппинг лиги и сезона
        league_id = league.id,
        season_id = league.season ?: 0,

        // Baseball обычно не использует rounds, stages, groups
        round = null,
        stage = null,
        group = null,

        // Baseball может не возвращать referee и venue в некоторых случаях
        referee_id = null,
        venue = null
    )
}

/**
 * Маппинг статусов Baseball в числовые коды для существующей модели
 *
 * Available Statuses (из документации API-Baseball):
 * - NS: Not Started
 * - IN1-IN9: Inning 1-9 (In Play)
 * - FT: Finished (Game Finished)
 * - POST: Postponed
 * - CANC: Cancelled
 * - INTR: Interrupted
 * - ABD: Abandoned
 *
 * Коды для DataModel:
 * - 1: Not Started (NS)
 * - 2: In Play (IN1, IN2, IN3, IN4, IN5, IN6, IN7, IN8, IN9)
 * - 3: Finished (FT)
 * - 4: Cancelled/Postponed/Interrupted/Abandoned (CANC, POST, INTR, ABD)
 */
private fun mapBaseballStatusToCode(shortStatus: String): Int {
    return when (shortStatus.uppercase()) {
        "NS" -> 1                                                                   // Not Started
        "IN1", "IN2", "IN3", "IN4", "IN5", "IN6", "IN7", "IN8", "IN9" -> 2        // In Play (Innings)
        "FT" -> 3                                                                   // Finished
        "POST", "CANC", "INTR", "ABD" -> 4                                         // Postponed/Cancelled/Interrupted/Abandoned
        else -> 1                                                                   // Default: Not Started
    }
}

/**
 * Извлечь информацию о текущем иннинге из статуса
 *
 * Для live игр API может возвращать timer типа "Top 5", "Bottom 7"
 * Для finished игр timer обычно null
 *
 * @param status Короткий статус ("IN1", "IN5", "FT", etc.)
 * @param timer Текущий иннинг ("Top 5", "Bottom 7", null)
 * @return Текст для отображения ("Top 5", "Inning 7", "")
 */
private fun extractInningInfo(status: String, timer: String?): String {
    return when {
        status.startsWith("IN") && timer != null -> timer     // "Top 5", "Bottom 7"
        status == "FT" -> ""                                  // Пустая строка для finished
        else -> ""                                            // Пустая строка для NS
    }
}

/**
 * Конвертировать Baseball команду (BaseballTeamDto) в HomeTeam
 *
 * @param country Страна проведения игры
 * @return HomeTeam с данными команды
 */
private fun BaseballTeamDto.toHomeTeam(country: BaseballCountryDto): HomeTeam {
    return HomeTeam(
        team_id = id,
        name = name,
        common_name = name,
        short_code = name.take(3).uppercase(),  // Первые 3 буквы названия
        logo = logo ?: "",  // URL изображения команды или пустая строка
        country = Country(
            country_id = country.id ?: 0,
            name = country.name ?: "",
            country_code = country.code ?: "",
            continent = ""  // Baseball API не предоставляет информацию о континенте
        )
    )
}

/**
 * Конвертировать Baseball команду (BaseballTeamDto) в AwayTeam
 *
 * Аналогично toHomeTeam(), маппим гостевую команду как "away team"
 *
 * @param country Страна проведения игры
 * @return AwayTeam с данными команды
 */
private fun BaseballTeamDto.toAwayTeam(country: BaseballCountryDto): AwayTeam {
    return AwayTeam(
        team_id = id,
        name = name,
        common_name = name,
        short_code = name.take(3).uppercase(),
        logo = logo ?: "",
        country = Country(
            country_id = country.id ?: 0,
            name = country.name ?: "",
            country_code = country.code ?: "",
            continent = ""
        )
    )
}
