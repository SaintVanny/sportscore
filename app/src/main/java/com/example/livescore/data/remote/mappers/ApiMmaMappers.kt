package com.example.livescore.data.remote.mappers

import com.example.livescore.data.remote.dto.apimma.FightResponse
import com.example.livescore.data.remote.dto.apimma.MmaCountryDto
import com.example.livescore.data.remote.dto.apimma.MmaFighterDto
import com.example.livescore.data.remote.dto.matches.*
import com.example.livescore.domain.models.DataModel

/**
 * Мапперы для конвертации DTO из API-MMA v1.4.7 в существующие модели приложения
 *
 * FightResponse (API-MMA) → DataModel (domain модель приложения)
 *
 * КЛЮЧЕВЫЕ ОСОБЕННОСТИ МАППИНГА:
 * 1. Маппинг бойцов (fighters) на "teams" (home_team/away_team)
 * 2. Маппинг статусов MMA (NS, LIVE, FT, EOR, etc.) на status_code
 * 3. Обработка счёта MMA (может быть null для upcoming боёв)
 * 4. Извлечение информации о раунде из status.timer
 */

/**
 * Конвертировать FightResponse (MMA) в DataModel
 *
 * Маппинг полей:
 * - id → match_id
 * - date → match_start_iso
 * - status.short → status_code (NS→1, LIVE/IN/PF/EOR/WO→2, FT→3)
 * - scores.home/away → stats.home_score/away_score
 * - teams.home/away → home_team/away_team (бойцы представлены как "команды")
 * - league.season → season_id (год сезона)
 */
fun FightResponse.toDataModel(): DataModel {
    return DataModel(
        match_id = id,
        match_start = date,  // ISO формат: "2023-08-26T23:00:00+00:00"
        match_start_iso = date,
        status = status.long,  // "Not Started", "In Progress", "Finished"
        status_code = mapMmaStatusToCode(status.short),
        minute = extractRoundInfo(status.short, status.timer),

        // Маппинг бойцов на home_team/away_team
        home_team = teams.home.toHomeTeam(country),
        away_team = teams.away.toAwayTeam(country),

        // Маппинг счёта (может быть null для upcoming боёв)
        stats = Stats(
            home_score = scores?.home ?: 0,  // Количество раундов/очков или 0
            away_score = scores?.away ?: 0,
            ht_score = "",  // MMA не использует концепцию "half-time"
            ft_score = if (status.short == "FT") {
                "${scores?.home ?: 0}-${scores?.away ?: 0}"
            } else {
                ""
            },
            et_score = "",  // Не применимо для MMA
            ps_score = ""   // Не применимо для MMA
        ),

        // Маппинг лиги (организации) и сезона
        league_id = league.id,
        season_id = league.season ?: 0,

        // MMA обычно не использует rounds, stages, groups
        round = null,
        stage = null,
        group = null,

        // MMA может не возвращать referee и venue в некоторых случаях
        referee_id = null,
        venue = null
    )
}

/**
 * Маппинг статусов MMA в числовые коды для существующей модели
 *
 * Available Statuses (из документации API-MMA):
 * - NS: Not Started
 * - IN: Intros
 * - PF: Pre-fight
 * - LIVE: In Progress
 * - EOR: End of Round
 * - FT: Finished
 * - WO: Walkouts
 * - CANC: Cancelled
 * - PST: Postponed
 *
 * Коды для DataModel:
 * - 1: Not Started (NS)
 * - 2: In Play (IN, PF, LIVE, EOR, WO)
 * - 3: Finished (FT)
 * - 4: Cancelled/Postponed (CANC, PST)
 */
private fun mapMmaStatusToCode(shortStatus: String): Int {
    return when (shortStatus.uppercase()) {
        "NS" -> 1                                   // Not Started
        "IN" -> 2                                   // Intros (In Progress)
        "PF" -> 2                                   // Pre-fight (In Progress)
        "LIVE" -> 2                                 // In Progress
        "EOR" -> 2                                  // End of Round (In Progress)
        "WO" -> 2                                   // Walkouts (In Progress)
        "FT" -> 3                                   // Finished
        "CANC" -> 4                                 // Cancelled
        "PST" -> 4                                  // Postponed
        else -> 1                                   // Default: Not Started
    }
}

/**
 * Извлечь информацию о текущем раунде из статуса
 *
 * Для live боёв API может возвращать timer типа "Round 2", "Round 3"
 * Для finished боёв timer обычно null
 *
 * @param status Короткий статус ("LIVE", "EOR", "FT", etc.)
 * @param timer Текущий раунд ("Round 2", "Round 3", null)
 * @return Текст для отображения ("Round 2", "End of Round 3", "")
 */
private fun extractRoundInfo(status: String, timer: String?): String {
    return when {
        status == "LIVE" && timer != null -> timer     // "Round 2"
        status == "EOR" && timer != null -> "End of $timer"  // "End of Round 2"
        status == "WO" -> "Walkouts"                   // Walkouts
        status == "IN" -> "Intros"                     // Intros
        status == "PF" -> "Pre-fight"                  // Pre-fight
        else -> ""                                     // Пустая строка для NS, FT
    }
}

/**
 * Конвертировать бойца (MmaFighterDto) в HomeTeam
 *
 * В MMA нет "команд" в классическом понимании, но существующая модель
 * требует HomeTeam/AwayTeam. Маппим каждого бойца как отдельную "команду".
 *
 * @param country Страна проведения боя
 * @return HomeTeam с данными бойца
 */
private fun MmaFighterDto.toHomeTeam(country: MmaCountryDto): HomeTeam {
    return HomeTeam(
        team_id = id,
        name = name,
        common_name = name,
        short_code = name.take(3).uppercase(),  // Первые 3 буквы имени
        logo = logo ?: "",  // URL изображения бойца или пустая строка
        country = Country(
            country_id = country.id ?: 0,
            name = country.name ?: "",
            country_code = country.code ?: "",
            continent = ""  // MMA API не предоставляет информацию о континенте
        )
    )
}

/**
 * Конвертировать бойца (MmaFighterDto) в AwayTeam
 *
 * Аналогично toHomeTeam(), маппим второго бойца как "away team"
 *
 * @param country Страна проведения боя
 * @return AwayTeam с данными бойца
 */
private fun MmaFighterDto.toAwayTeam(country: MmaCountryDto): AwayTeam {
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
