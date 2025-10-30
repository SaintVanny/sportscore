package com.example.livescore.data.remote.mappers

import com.example.livescore.data.remote.dto.apihockey.*
import com.example.livescore.data.remote.dto.matchdetails.*
import com.example.livescore.domain.models.MatchDetailsModel

/**
 * Мапперы для конвертации детальной информации о Hockey матче из API-Hockey v1
 *
 * Преобразуют данные из эндпоинта /games?id={id} в модели приложения:
 * - GameResponse → MatchDetailsModel
 * - HockeyPeriodsDto → List<MatchStatistic> (периоды как статистика)
 * - GameResponse → List<MatchEvent> (mock-события на основе счёта)
 * - StatusDto → status_code (для определения live-статуса)
 *
 * ВАЖНО: API-Hockey не предоставляет детальную статистику матча или составы.
 * Поэтому используем адаптированный подход:
 * - Счёт по периодам (periods: "X-Y" формат) представляется как "статистика"
 * - Mock-события генерируются на основе счёта
 * - Составы возвращаются пустыми (null)
 */

// ============================================================
// БАЗОВАЯ КОНВЕРТАЦИЯ ИГРЫ (GameResponse → MatchDetailsModel)
// ============================================================

/**
 * Конвертировать Hockey игру в MatchDetailsModel
 *
 * Преобразует ответ от API-Hockey в унифицированную модель приложения.
 * Заполняет доступные поля, остальные оставляет пустыми/null.
 *
 * @return MatchDetailsModel с заполненными данными о матче
 *
 * Пример использования:
 * ```
 * val gameResponse = apiHockeyApi.getGameById(8279).response.firstOrNull()
 * val matchDetails = gameResponse?.toMatchDetailsModel()
 * ```
 */
fun GameResponse.toMatchDetailsModel(): MatchDetailsModel {
    return MatchDetailsModel(
        match_id = id,
        match_start = date,  // ISO 8601 формат
        match_start_iso = date,
        status = status.long,  // "Not Started", "First Period", "Game Finished"
        status_code = status.toStatusCode(),  // 0 = upcoming, 1 = live, 3 = finished
        minute = status.toCurrentPeriod(),  // Текущий период (для live) или null

        // Команды
        home_team = teams.home.toHomeTeamForMatchDetails(country),
        away_team = teams.away.toAwayTeamForMatchDetails(country),

        // Статистика (счёт по периодам)
        match_statistics = periods.toMatchStatistics(teams, scores),

        // События (mock-данные на основе счёта)
        match_events = toMockMatchEvents(),

        // Составы (недоступны в API-Hockey)
        lineups = null,

        // Лига и турнирная информация
        league_id = league.id,
        season_id = null,  // API-Hockey не возвращает season_id напрямую

        // Дополнительная информация
        referee_id = null,
        venue = null,  // API-Hockey не предоставляет venue в /games endpoint
        round = null,
        group = null,
        stage = null,
        stats = null
    )
}

// ============================================================
// КОНВЕРТАЦИЯ СТАТУСА (StatusDto → status_code)
// ============================================================

/**
 * Конвертировать Hockey статус в числовой код для унификации с другими видами спорта
 *
 * Маппинг:
 * - NS (Not Started) → 0
 * - P1, P2, P3 (Periods 1-3) → 1 (live)
 * - OT (Overtime) → 1 (live)
 * - PT (Penalties Time) → 1 (live)
 * - BT (Break Time) → 1 (live, технически перерыв но игра ещё не завершена)
 * - POST, CANC, INTR, ABD, AW → 2 (отменено/отложено)
 * - FT, AOT, AP (Finished) → 3
 *
 * @return Числовой код статуса для логики приложения
 */
fun StatusDto.toStatusCode(): Int {
    return when (short.uppercase()) {
        "NS" -> 0  // Upcoming
        "P1", "P2", "P3" -> 1  // Live (периоды)
        "OT" -> 1  // Overtime (live)
        "PT" -> 1  // Penalties Time (live)
        "BT" -> 1  // Break Time (тоже считаем live)
        "POST", "CANC", "INTR", "ABD", "AW" -> 2  // Отменено/отложено
        "FT", "AOT", "AP" -> 3  // Finished (обычный/овертайм/буллиты)
        else -> 0  // По умолчанию - upcoming
    }
}

/**
 * Извлечь номер текущего периода из статуса (для live-матчей)
 *
 * @return Номер периода (1-3) для live-матчей, 4 для OT, 5 для PT, null для остальных
 *
 * Примеры:
 * - "P1" → 1
 * - "P3" → 3
 * - "OT" → 4 (overtime)
 * - "PT" → 5 (penalties time)
 * - "BT" → null (break time, неизвестно какой именно период)
 * - "FT" → null
 */
fun StatusDto.toCurrentPeriod(): Int? {
    return when (short.uppercase()) {
        "P1" -> 1
        "P2" -> 2
        "P3" -> 3
        "OT" -> 4  // Overtime
        "PT" -> 5  // Penalties Time
        else -> null
    }
}

// ============================================================
// КОНВЕРТАЦИЯ КОМАНД (HockeyTeamDto → HomeTeam/AwayTeam для MatchDetails)
// ============================================================

/**
 * Конвертировать Hockey команду в HomeTeam для MatchDetailsModel
 *
 * API-Hockey предоставляет ограниченную информацию о команде (id, name, logo),
 * дополнительные поля заполняются дефолтными значениями
 *
 * ВАЖНО: Эта функция возвращает тип из пакета matchdetails,
 * в отличие от аналогичной функции в ApiHockeyMappers (пакет matches)
 */
private fun HockeyTeamDto.toHomeTeamForMatchDetails(countryDto: HockeyCountryDto): HomeTeam {
    return HomeTeam(
        team_id = id,
        name = name,
        common_name = name,  // API-Hockey не различает name и common_name
        short_code = name.take(3).uppercase(),  // Генерируем сокращение из первых 3 букв
        logo = logo ?: "",
        country = countryDto.toCountryForMatchDetails()
    )
}

/**
 * Конвертировать Hockey команду в AwayTeam для MatchDetailsModel
 *
 * Аналогично toHomeTeamForMatchDetails(), но для гостевой команды
 *
 * ВАЖНО: Эта функция возвращает тип из пакета matchdetails
 */
private fun HockeyTeamDto.toAwayTeamForMatchDetails(countryDto: HockeyCountryDto): AwayTeam {
    return AwayTeam(
        team_id = id,
        name = name,
        common_name = name,
        short_code = name.take(3).uppercase(),
        logo = logo ?: "",
        country = countryDto.toCountryForMatchDetails()
    )
}

/**
 * Конвертировать Hockey страну в Country для MatchDetailsModel
 *
 * API-Hockey предоставляет (id, name, code), остальные поля заполняются дефолтами
 *
 * ВАЖНО: Эта функция возвращает тип из пакета matchdetails
 */
private fun HockeyCountryDto.toCountryForMatchDetails(): Country {
    return Country(
        country_id = id ?: 0,
        name = name ?: "",
        country_code = code ?: "",
        continent = ""  // API-Hockey не предоставляет информацию о континенте
    )
}

// ============================================================
// СТАТИСТИКА МАТЧА (HockeyPeriodsDto → MatchStatistic)
// ============================================================

/**
 * Конвертировать счёт по периодам в список MatchStatistic
 *
 * В Hockey "статистикой" матча является счёт по периодам (P1-P3, OT, Penalties).
 * Создаём 2 элемента: для домашней и гостевой команды.
 *
 * Каждый период представляется как отдельный показатель в модели статистики.
 * Это позволяет использовать существующую структуру MatchStatistic без изменений.
 *
 * ВАЖНО: periods.first возвращается в формате "X-Y" (например, "0-1"),
 * где X - счёт домашних, Y - счёт гостевых в данном периоде
 *
 * Маппинг полей:
 * - goals → total (общий счёт из scores)
 * - attacks → period_1
 * - dangerous_attacks → period_2
 * - ball_safe → period_3
 * - fouls → over_time
 * - corners → penalties
 *
 * @param teams Информация о командах (для получения ID и названий)
 * @param scores Общий счёт (home, away)
 * @return Список из 2 элементов (home и away статистика)
 */
fun HockeyPeriodsDto.toMatchStatistics(
    teams: HockeyTeamsDto,
    scores: HockeyScoresDto
): List<MatchStatistic> {
    val homeStats = toMatchStatisticForTeam(teams.home, scores.home, isHome = true)
    val awayStats = toMatchStatisticForTeam(teams.away, scores.away, isHome = false)

    return listOf(homeStats, awayStats)
}

/**
 * Конвертировать счёт команды в MatchStatistic
 *
 * Парсит строки формата "X-Y" из periods и извлекает счёт для конкретной команды
 *
 * Основные показатели:
 * - goals (голы/goals) — общий счёт команды (total)
 * - attacks → period_1 (счёт в 1-м периоде)
 * - dangerous_attacks → period_2 (счёт во 2-м периоде)
 * - ball_safe → period_3 (счёт в 3-м периоде)
 * - fouls → over_time (счёт в овертайме)
 * - corners → penalties (счёт в буллитах)
 * - Остальные поля заполняются нулями (не применимо к Hockey)
 *
 * @param team Информация о команде
 * @param totalScore Общий итоговый счёт команды
 * @param isHome true если домашняя команда (берём первое число из "X-Y"), false для гостей
 * @return MatchStatistic для отображения в UI
 */
private fun HockeyPeriodsDto.toMatchStatisticForTeam(
    team: HockeyTeamDto,
    totalScore: Int,
    isHome: Boolean
): MatchStatistic {
    return MatchStatistic(
        team_id = team.id,
        team_name = team.name,

        // Основные показатели Hockey
        goals = totalScore,  // Используем goals для хранения общего количества голов

        // Детализация по периодам (используем неиспользуемые в Hockey поля)
        attacks = parsePeriodScore(first, isHome),           // P1 score
        dangerous_attacks = parsePeriodScore(second, isHome), // P2 score
        ball_safe = parsePeriodScore(third, isHome),         // P3 score
        fouls = parsePeriodScore(overtime, isHome),          // Overtime score (note: это не фолы!)
        corners = parsePeriodScore(penalties, isHome),       // Penalties score

        // Остальные показатели не применимы к Hockey, заполняем нулями
        free_kick = 0,
        goal_attempts = 0,
        goal_kick = 0,
        injuries = 0,
        offsides = 0,
        penalties = 0,
        possessionpercent = 0,
        possessiontime = 0,
        redcards = 0,
        shots_blocked = 0,
        shots_off_target = 0,
        shots_on_target = 0,
        shots_total = 0,
        substitutions = 0,
        throw_in = 0,
        yellowcards = 0,
        yellowredcards = 0
    )
}

/**
 * Парсить счёт периода из формата "X-Y"
 *
 * API-Hockey возвращает счёт каждого периода в формате "X-Y",
 * где X - счёт домашней команды, Y - счёт гостевой команды
 *
 * @param periodScore Строка формата "X-Y" (например, "0-1") или null
 * @param isHome true для домашней команды (берём X), false для гостевой (берём Y)
 * @return Числовой счёт или 0 если периода не было или произошла ошибка парсинга
 *
 * Примеры:
 * - parsePeriodScore("0-1", true) → 0
 * - parsePeriodScore("0-1", false) → 1
 * - parsePeriodScore("2-3", true) → 2
 * - parsePeriodScore(null, true) → 0
 * - parsePeriodScore("invalid", true) → 0
 */
private fun parsePeriodScore(periodScore: String?, isHome: Boolean): Int {
    if (periodScore == null) return 0

    return try {
        val parts = periodScore.split("-")
        if (parts.size != 2) return 0

        val homeScore = parts[0].trim().toIntOrNull() ?: 0
        val awayScore = parts[1].trim().toIntOrNull() ?: 0

        if (isHome) homeScore else awayScore
    } catch (e: Exception) {
        0  // В случае любой ошибки парсинга возвращаем 0
    }
}

// ============================================================
// MOCK-СОБЫТИЯ (GameResponse → List<MatchEvent>)
// ============================================================

/**
 * Генерировать mock-события на основе счёта по периодам
 *
 * API-Hockey не предоставляет реальные события матча через /games endpoint.
 * Поэтому генерируем упрощённые события для демонстрации функционала UI.
 *
 * Логика генерации:
 * - Для каждого периода, где команда забила голы (score > 0),
 *   создаём событие "X goals in P1/P2/P3"
 * - Для овертайма и буллитов создаём отдельные события
 * - Если score > 1, указываем количество в описании
 *
 * @return Список mock-событий для отображения в UI
 *
 * ВАЖНО: Это временное решение для демонстрации.
 * В будущем можно использовать реальные события через /games/events endpoint.
 */
fun GameResponse.toMockMatchEvents(): List<MatchEvent> {
    val events = mutableListOf<MatchEvent>()

    // Домашняя команда - периоды
    val homeP1 = parsePeriodScore(periods.first, isHome = true)
    val homeP2 = parsePeriodScore(periods.second, isHome = true)
    val homeP3 = parsePeriodScore(periods.third, isHome = true)
    val homeOT = parsePeriodScore(periods.overtime, isHome = true)
    val homePT = parsePeriodScore(periods.penalties, isHome = true)

    if (homeP1 > 0) events.add(createPeriodEvent(1, teams.home, homeP1))
    if (homeP2 > 0) events.add(createPeriodEvent(2, teams.home, homeP2))
    if (homeP3 > 0) events.add(createPeriodEvent(3, teams.home, homeP3))
    if (homeOT > 0) events.add(createOvertimeEvent(teams.home, homeOT))
    if (homePT > 0) events.add(createPenaltiesEvent(teams.home, homePT))

    // Гостевая команда - периоды
    val awayP1 = parsePeriodScore(periods.first, isHome = false)
    val awayP2 = parsePeriodScore(periods.second, isHome = false)
    val awayP3 = parsePeriodScore(periods.third, isHome = false)
    val awayOT = parsePeriodScore(periods.overtime, isHome = false)
    val awayPT = parsePeriodScore(periods.penalties, isHome = false)

    if (awayP1 > 0) events.add(createPeriodEvent(1, teams.away, awayP1))
    if (awayP2 > 0) events.add(createPeriodEvent(2, teams.away, awayP2))
    if (awayP3 > 0) events.add(createPeriodEvent(3, teams.away, awayP3))
    if (awayOT > 0) events.add(createOvertimeEvent(teams.away, awayOT))
    if (awayPT > 0) events.add(createPenaltiesEvent(teams.away, awayPT))

    // Сортируем события по периодам (minute поле используем как номер периода)
    return events.sortedBy { it.minute }
}

/**
 * Создать событие для периода
 *
 * @param period Номер периода (1-3)
 * @param team Команда, которая забила голы
 * @param goals Количество голов в данном периоде
 * @return MatchEvent для отображения в UI
 */
private fun createPeriodEvent(period: Int, team: HockeyTeamDto, goals: Int): MatchEvent {
    return MatchEvent(
        minute = period,  // Используем номер периода как "минуту"
        extra_minute = 0,
        team_id = team.id,
        type = "goal",  // Тип события для Hockey
        player_id = 0,
        player_name = team.name,
        related_player_id = 0,
        related_player_name = "",
        own_goal = false,
        penalty = false,
        result = "${goals} goal${if (goals > 1) "s" else ""} in P$period",
        reason = "Period $period",
        injured = ""
    )
}

/**
 * Создать событие для овертайма
 *
 * @param team Команда, которая забила голы в овертайме
 * @param goals Количество голов в овертайме
 * @return MatchEvent для отображения в UI
 */
private fun createOvertimeEvent(team: HockeyTeamDto, goals: Int): MatchEvent {
    return MatchEvent(
        minute = 4,  // OT как "4-й период"
        extra_minute = 0,
        team_id = team.id,
        type = "goal",
        player_id = 0,
        player_name = team.name,
        related_player_id = 0,
        related_player_name = "",
        own_goal = false,
        penalty = false,
        result = "${goals} goal${if (goals > 1) "s" else ""} in OT",
        reason = "Overtime",
        injured = ""
    )
}

/**
 * Создать событие для буллитов (penalties)
 *
 * @param team Команда, которая забила голы в буллитах
 * @param goals Количество голов в буллитах
 * @return MatchEvent для отображения в UI
 */
private fun createPenaltiesEvent(team: HockeyTeamDto, goals: Int): MatchEvent {
    return MatchEvent(
        minute = 5,  // Penalties как "5-й период"
        extra_minute = 0,
        team_id = team.id,
        type = "goal",
        player_id = 0,
        player_name = team.name,
        related_player_id = 0,
        related_player_name = "",
        own_goal = false,
        penalty = true,  // Помечаем что это буллит
        result = "${goals} goal${if (goals > 1) "s" else ""} in Penalties",
        reason = "Penalties",
        injured = ""
    )
}
