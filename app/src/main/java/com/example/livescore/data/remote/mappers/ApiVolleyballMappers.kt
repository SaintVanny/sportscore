package com.example.livescore.data.remote.mappers

import com.example.livescore.data.remote.dto.apivolleyball.GameResponse
import com.example.livescore.data.remote.dto.apivolleyball.VolleyballCountryDto
import com.example.livescore.data.remote.dto.apivolleyball.VolleyballPeriodsDto
import com.example.livescore.data.remote.dto.apivolleyball.VolleyballScoresDto
import com.example.livescore.data.remote.dto.apivolleyball.VolleyballTeamDto
import com.example.livescore.data.remote.dto.matches.*
import com.example.livescore.domain.models.DataModel

/**
 * Мапперы для конвертации DTO из API-Volleyball v1.0.1 в существующие модели приложения
 *
 * GameResponse (API-Volleyball) → DataModel (domain модель приложения)
 *
 * КЛЮЧЕВЫЕ ОСОБЕННОСТИ МАППИНГА:
 * 1. scores.home/away.total - количество выигранных сетов (не очки!)
 * 2. status.short - NS, S1-S5, FT, POST, CANC, INTR, ABD, AW
 * 3. Матч может длиться 3-5 сетов (обычно до 3 или до 2 выигранных)
 * 4. league.season - STRING ("2021"), нужно парсить в Int
 */

/**
 * Конвертировать GameResponse (Volleyball) в DataModel
 *
 * Маппинг полей:
 * - id → match_id
 * - date → match_start_iso
 * - status.short → status_code (NS→1, S1-S5→2, FT→3)
 * - scores.home/away.total → stats.home_score/away_score (счет по сетам)
 * - scores детали → используются для ht_score (промежуточный счет)
 * - league.season → season_id (парсим STRING в Int)
 */
fun GameResponse.toDataModel(): DataModel {
    return DataModel(
        match_id = id,
        match_start = "$date $time",  // "2025-10-26 14:00"
        match_start_iso = date,       // "2025-10-26"
        status = status.long ?: "Unknown",  // "Set 3", "Game Finished", "Not Started", etc.
        status_code = mapVolleyballStatusToCode(status.short),
        minute = extractCurrentSet(status.short),

        // Маппинг команд
        home_team = teams.home.toHomeTeam(country),
        away_team = teams.away.toAwayTeam(country),

        // Маппинг счёта
        stats = Stats(
            home_score = scores.home ?: 0,  // Количество выигранных сетов
            away_score = scores.away ?: 0,  // Количество выигранных сетов
            ht_score = formatHalfTimeScore(periods),  // Промежуточный счет (сеты 1-2)
            ft_score = if (status.short?.uppercase() == "FT") {
                "${scores.home ?: 0}-${scores.away ?: 0}"
            } else {
                ""
            },
            et_score = "",  // Volleyball не использует extra time
            ps_score = ""   // Volleyball не использует penalties
        ),

        // Маппинг лиги и сезона
        league_id = league.id,
        season_id = league.season ?: getCurrentYear(),

        // Volleyball может использовать stage (Final, Semi-final, и т.д.)
        stage = stage?.let { Stage(name = it, stage_id = 0) },
        round = week?.let { Round(is_current = 0, name = it, round_id = 0) },
        group = null,

        // Volleyball обычно не возвращает referee и venue
        referee_id = null,
        venue = null
    )
}

/**
 * Маппинг статусов Volleyball в числовые коды для существующей модели
 *
 * Коды:
 * - 1: Not Started (NS)
 * - 2: In Play (S1, S2, S3, S4, S5)
 * - 3: Finished (FT)
 * - 4: Cancelled/Postponed (POST, CANC, INTR, ABD)
 * - 5: Awarded (AW)
 */
private fun mapVolleyballStatusToCode(shortStatus: String?): Int {
    return when (shortStatus?.uppercase()) {
        "NS" -> 1                                 // Not Started
        "S1", "S2", "S3", "S4", "S5" -> 2        // Sets 1-5 (In Play)
        "FT" -> 3                                 // Finished
        "POST", "CANC", "INTR", "ABD" -> 4       // Postponed/Cancelled/Interrupted/Abandoned
        "AW" -> 5                                 // Awarded
        else -> 1                                 // Default: Not Started
    }
}

/**
 * Извлечь текущий сет из статуса
 *
 * Формат:
 * - "Set 1" (идёт 1-й сет)
 * - "Set 3" (идёт 3-й сет)
 * - "" (если игра не началась или завершена)
 *
 * @param statusShort Короткий статус: "S1", "S2", "S3", "S4", "S5", etc.
 * @return Отформатированная строка для отображения пользователю
 */
private fun extractCurrentSet(statusShort: String?): String {
    return when (statusShort?.uppercase()) {
        "S1" -> "Set 1"
        "S2" -> "Set 2"
        "S3" -> "Set 3"
        "S4" -> "Set 4"
        "S5" -> "Set 5"
        else -> ""  // Пустая строка для NS, FT, POST, CANC, и т.д.
    }
}

/**
 * Форматировать промежуточный счёт (счет после первых двух сетов)
 *
 * Volleyball: матч обычно играется до 3 выигранных сетов (лучший из 5) или до 2 (лучший из 3).
 * "Halftime" в контексте волейбола = счет после первых 2 сетов.
 *
 * Примеры:
 * - Домашняя команда выиграла оба сета → "2-0"
 * - Каждая команда выиграла по сету → "1-1"
 * - Игра не началась → "0-0"
 *
 * @param periods Объект VolleyballPeriodsDto с детализацией очков по каждому сету
 * @return Строка формата "X-Y" с количеством выигранных сетов после первых двух
 */
private fun formatHalfTimeScore(periods: VolleyballPeriodsDto?): String {
    return try {
        if (periods == null) return "0-0"

        var homeSetsWon = 0
        var awaySetsWon = 0

        // Проверяем 1-й сет
        periods.first?.let { first ->
            if (first.home != null && first.away != null) {
                if (first.home > first.away) {
                    homeSetsWon++
                } else if (first.away > first.home) {
                    awaySetsWon++
                }
            }
        }

        // Проверяем 2-й сет
        periods.second?.let { second ->
            if (second.home != null && second.away != null) {
                if (second.home > second.away) {
                    homeSetsWon++
                } else if (second.away > second.home) {
                    awaySetsWon++
                }
            }
        }

        "$homeSetsWon-$awaySetsWon"
    } catch (e: Exception) {
        // В случае ошибки возвращаем "0-0"
        "0-0"
    }
}

/**
 * Extension метод для конвертации VolleyballTeamDto в HomeTeam
 *
 * @param country Информация о стране для заполнения country поля
 * @return HomeTeam объект для DataModel
 */
private fun VolleyballTeamDto.toHomeTeam(country: VolleyballCountryDto): HomeTeam {
    return HomeTeam(
        team_id = id,
        name = name ?: "Unknown",
        common_name = name ?: "Unknown",
        short_code = (name ?: "UNK").take(3).uppercase(),  // "Brazil" → "BRA"
        logo = logo ?: "",  // URL логотипа или пустая строка
        country = Country(
            country_id = country.id ?: 0,
            name = country.name ?: "Unknown",
            country_code = country.code ?: "",
            continent = ""  // Volleyball API не возвращает continent
        )
    )
}

/**
 * Extension метод для конвертации VolleyballTeamDto в AwayTeam
 *
 * @param country Информация о стране для заполнения country поля
 * @return AwayTeam объект для DataModel
 */
private fun VolleyballTeamDto.toAwayTeam(country: VolleyballCountryDto): AwayTeam {
    return AwayTeam(
        team_id = id,
        name = name ?: "Unknown",
        common_name = name ?: "Unknown",
        short_code = (name ?: "UNK").take(3).uppercase(),  // "Poland" → "POL"
        logo = logo ?: "",  // URL логотипа или пустая строка
        country = Country(
            country_id = country.id ?: 0,
            name = country.name ?: "Unknown",
            country_code = country.code ?: "",
            continent = ""  // Volleyball API не возвращает continent
        )
    )
}

/**
 * Получить текущий год для использования как fallback для season_id
 */
private fun getCurrentYear(): Int {
    return java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
}
