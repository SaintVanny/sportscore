package com.example.livescore.data.remote.mappers

import com.example.livescore.data.remote.dto.apihockey.GameResponse
import com.example.livescore.data.remote.dto.apihockey.HockeyCountryDto
import com.example.livescore.data.remote.dto.apihockey.HockeyPeriodsDto
import com.example.livescore.data.remote.dto.apihockey.HockeyTeamDto
import com.example.livescore.data.remote.dto.matches.*
import com.example.livescore.domain.models.DataModel

/**
 * Мапперы для конвертации DTO из API-Hockey v1 в существующие модели приложения
 *
 * GameResponse (API-Hockey) → DataModel (domain модель приложения)
 *
 * КЛЮЧЕВЫЕ ОСОБЕННОСТИ МАППИНГА:
 * 1. Парсинг periods (STRING "X-Y" → числа для ht_score)
 * 2. Маппинг статусов (P1-P3, OT, PT, FT, AOT, AP → status_code)
 * 3. Извлечение текущего периода из status.short + timer
 * 4. league.season уже Int, не нужно парсить
 */

/**
 * Конвертировать GameResponse (Hockey) в DataModel
 *
 * Маппинг полей:
 * - id → match_id
 * - date → match_start_iso
 * - status.short → status_code (NS→1, P1-P3/OT→2, FT/AOT/AP→3)
 * - scores.home/away → stats.home_score/away_score
 * - periods.overtime → stats.et_score
 * - periods.penalties → stats.ps_score
 * - league.season → season_id (уже Int!)
 */
fun GameResponse.toDataModel(): DataModel {
    return DataModel(
        match_id = id,
        match_start = date,  // ISO формат: "2025-10-23T00:30:00+00:00"
        match_start_iso = date,
        status = status.long,  // "First Period", "Game Finished", etc.
        status_code = mapHockeyStatusToCode(status.short),
        minute = extractPeriodInfo(status.short, timer),

        // Маппинг команд
        home_team = teams.home.toHomeTeam(country),
        away_team = teams.away.toAwayTeam(country),

        // Маппинг счёта с парсингом periods
        stats = Stats(
            home_score = scores.home,  // Итоговый счёт (прямое число)
            away_score = scores.away,  // Итоговый счёт (прямое число)
            ht_score = formatHalfTimeScore(periods),  // Сумма first + second периодов
            ft_score = if (status.short in listOf("FT", "AOT", "AP")) {
                "${scores.home}-${scores.away}"
            } else {
                ""
            },
            et_score = periods.overtime ?: "",  // "0-1" или пустая строка (овертайм)
            ps_score = periods.penalties ?: ""  // "0-0" или пустая строка (буллиты)
        ),

        // Маппинг лиги и сезона
        league_id = league.id,
        season_id = league.season,  // Уже Int (2025), не нужно парсить!

        // Hockey обычно не использует rounds, stages, groups
        round = null,
        stage = null,
        group = null,

        // Hockey может не возвращать referee и venue
        referee_id = null,
        venue = null
    )
}

/**
 * Маппинг статусов Hockey в числовые коды для существующей модели
 *
 * Коды:
 * - 1: Not Started (NS)
 * - 2: In Play (P1, P2, P3, OT, PT, BT)
 * - 3: Finished (FT, AOT, AP)
 * - 4: Cancelled/Postponed (POST, CANC, INTR, ABD)
 * - 5: Awarded (AW)
 */
private fun mapHockeyStatusToCode(shortStatus: String): Int {
    return when (shortStatus.uppercase()) {
        "NS" -> 1                               // Not Started
        "P1", "P2", "P3" -> 2                  // Periods 1-3 (In Play)
        "OT" -> 2                               // Over Time (In Play)
        "PT" -> 2                               // Penalties Time (In Play)
        "BT" -> 2                               // Break Time (In Play)
        "FT" -> 3                               // Finished
        "AOT" -> 3                              // After Over Time (Finished)
        "AP" -> 3                               // After Penalties (Finished)
        "POST", "CANC", "INTR", "ABD" -> 4     // Postponed/Cancelled/Interrupted/Abandoned
        "AW" -> 5                               // Awarded
        else -> 1                               // Default: Not Started
    }
}

/**
 * Извлечь информацию о текущем периоде/овертайме из статуса
 *
 * Формат:
 * - "P1 15:23" (первый период, 15:23 времени)
 * - "OT 2:45" (овертайм, 2:45 времени)
 * - "Penalties" (буллиты)
 * - "" (если игра не началась или завершена)
 *
 * @param statusShort Короткий статус: "P1", "P2", "P3", "OT", "PT", etc.
 * @param timer Время в игре: "15:23" или null
 * @return Отформатированная строка для отображения пользователю
 */
private fun extractPeriodInfo(statusShort: String, timer: String?): String {
    return when (statusShort) {
        "P1" -> "P1 ${timer ?: ""}"      // "P1 15:23"
        "P2" -> "P2 ${timer ?: ""}"      // "P2 8:42"
        "P3" -> "P3 ${timer ?: ""}"      // "P3 19:59"
        "OT" -> "OT ${timer ?: ""}"      // "OT 2:45"
        "PT" -> "Penalties"               // "Penalties" (буллиты)
        "BT" -> "Break"                   // "Break" (перерыв)
        else -> ""                        // Пустая строка для NS, FT, AOT, AP
    }.trim()
}

/**
 * Форматировать счёт первого тайма (сумма первого + второго периодов)
 *
 * Hockey имеет 3 периода по 20 минут. "Первый тайм" = первые 2 периода.
 *
 * Примеры:
 * - periods: {first: "0-1", second: "0-0"} → ht_score: "0-1"
 * - periods: {first: "1-0", second: "2-1"} → ht_score: "3-1"
 * - periods: {first: null, second: null} → ht_score: "0-0"
 *
 * @param periods Объект HockeyPeriodsDto с полями first, second, third, overtime, penalties
 * @return Строка формата "X-Y" с суммой первых двух периодов
 */
private fun formatHalfTimeScore(periods: HockeyPeriodsDto): String {
    return try {
        // Парсим счёт первого периода
        val (homeFirst, awayFirst) = parsePeriodScore(periods.first)

        // Парсим счёт второго периода
        val (homeSecond, awaySecond) = parsePeriodScore(periods.second)

        // Возвращаем сумму
        "${homeFirst + homeSecond}-${awayFirst + awaySecond}"
    } catch (e: Exception) {
        // В случае ошибки парсинга возвращаем "0-0"
        "0-0"
    }
}

/**
 * Парсить строку периода "X-Y" в пару чисел (Pair<Int, Int>)
 *
 * Примеры:
 * - "0-1" → Pair(0, 1)
 * - "2-3" → Pair(2, 3)
 * - null → Pair(0, 0)
 * - "invalid" → Pair(0, 0)
 *
 * @param period Строка формата "X-Y" или null
 * @return Пара чисел (homeScore, awayScore)
 */
private fun parsePeriodScore(period: String?): Pair<Int, Int> {
    // Если period null или пустая строка → возвращаем (0, 0)
    if (period.isNullOrBlank()) return 0 to 0

    // Разделяем по дефису: "0-1" → ["0", "1"]
    val parts = period.split("-")

    // Если формат невалидный (не 2 части) → возвращаем (0, 0)
    if (parts.size != 2) return 0 to 0

    // Парсим числа с fallback на 0 если парсинг не удался
    val home = parts[0].trim().toIntOrNull() ?: 0
    val away = parts[1].trim().toIntOrNull() ?: 0

    return home to away
}

/**
 * Extension метод для конвертации HockeyTeamDto в HomeTeam
 *
 * @param country Информация о стране для заполнения country поля
 * @return HomeTeam объект для DataModel
 */
private fun HockeyTeamDto.toHomeTeam(country: HockeyCountryDto): HomeTeam {
    return HomeTeam(
        team_id = id,
        name = name,
        common_name = name,
        short_code = name.take(3).uppercase(),  // "Calgary Flames" → "CAL"
        logo = logo ?: "",  // URL логотипа или пустая строка
        country = Country(
            country_id = country.id,
            name = country.name,
            country_code = country.code ?: "",
            continent = ""  // Hockey API не возвращает continent
        )
    )
}

/**
 * Extension метод для конвертации HockeyTeamDto в AwayTeam
 *
 * @param country Информация о стране для заполнения country поля
 * @return AwayTeam объект для DataModel
 */
private fun HockeyTeamDto.toAwayTeam(country: HockeyCountryDto): AwayTeam {
    return AwayTeam(
        team_id = id,
        name = name,
        common_name = name,
        short_code = name.take(3).uppercase(),  // "Montreal Canadiens" → "MON"
        logo = logo ?: "",  // URL логотипа или пустая строка
        country = Country(
            country_id = country.id,
            name = country.name,
            country_code = country.code ?: "",
            continent = ""  // Hockey API не возвращает continent
        )
    )
}
