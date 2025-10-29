package com.example.livescore.data.remote.mappers

import com.example.livescore.data.remote.dto.apibasketball.*
import com.example.livescore.data.remote.dto.matchdetails.*
import com.example.livescore.domain.models.MatchDetailsModel

/**
 * Мапперы для конвертации детальной информации о Basketball матче из API-Basketball v1
 *
 * Преобразуют данные из эндпоинта /games?id={id} в модели приложения:
 * - GameResponse → MatchDetailsModel
 * - BasketballScoresDto → List<MatchStatistic> (четверти как статистика)
 * - GameResponse → List<MatchEvent> (mock-события на основе счёта)
 * - StatusDto → status_code (для определения live-статуса)
 *
 * ВАЖНО: API-Basketball не предоставляет детальную статистику матча, события или составы.
 * Поэтому используем адаптированный подход:
 * - Счёт по четвертям представляется как "статистика"
 * - Mock-события генерируются на основе счёта
 * - Составы возвращаются пустыми (null)
 */

// ============================================================
// БАЗОВАЯ КОНВЕРТАЦИЯ ИГРЫ (GameResponse → MatchDetailsModel)
// ============================================================

/**
 * Конвертировать Basketball игру в MatchDetailsModel
 *
 * Преобразует ответ от API-Basketball в унифицированную модель приложения.
 * Заполняет доступные поля, остальные оставляет пустыми/null.
 *
 * @return MatchDetailsModel с заполненными данными о матче
 *
 * Пример использования:
 * ```
 * val gameResponse = apiBasketballApi.getGameById(469543).response.firstOrNull()
 * val matchDetails = gameResponse?.toMatchDetailsModel()
 * ```
 */
fun GameResponse.toMatchDetailsModel(): MatchDetailsModel {
    return MatchDetailsModel(
        match_id = id,
        match_start = date,  // ISO 8601 формат
        match_start_iso = date,
        status = status.long,  // "Not Started", "Quarter 3", "Finished"
        status_code = status.toStatusCode(),  // 0 = upcoming, 1 = live, 3 = finished
        minute = status.toCurrentQuarter(),  // Текущая четверть (для live) или null

        // Команды
        home_team = teams.home.toHomeTeamForMatchDetails(country),
        away_team = teams.away.toAwayTeamForMatchDetails(country),

        // Статистика (счёт по четвертям)
        match_statistics = scores.toMatchStatistics(teams),

        // События (mock-данные на основе счёта)
        match_events = toMockMatchEvents(),

        // Составы (недоступны в API-Basketball)
        lineups = null,

        // Лига и турнирная информация
        league_id = league.id,
        season_id = null,  // API-Basketball не возвращает season_id напрямую

        // Дополнительная информация
        referee_id = null,
        venue = venue?.let {
            Venue(
                venue_id = 0,  // API-Basketball не предоставляет venue_id
                name = it,
                capacity = 0,
                city = "",
                country_id = country.id ?: 0
            )
        },
        round = null,
        group = null,
        stage = stage?.let {
            Stage(
                stage_id = 0,  // API-Basketball не предоставляет stage_id
                name = it
            )
        },
        stats = null
    )
}

// ============================================================
// КОНВЕРТАЦИЯ СТАТУСА (StatusDto → status_code)
// ============================================================

/**
 * Конвертировать Basketball статус в числовой код для унификации с другими видами спорта
 *
 * Маппинг:
 * - NS (Not Started) → 0
 * - Q1, Q2, Q3, Q4 (Quarters 1-4) → 1 (live)
 * - HT (Half Time) → 1 (live)
 * - OT (Overtime) → 1 (live)
 * - POST, CANC, INTR, ABD → 2 (отменено/отложено)
 * - FT (Finished) → 3
 *
 * @return Числовой код статуса для логики приложения
 */
fun StatusDto.toStatusCode(): Int {
    return when (short.uppercase()) {
        "NS" -> 0  // Upcoming
        "Q1", "Q2", "Q3", "Q4" -> 1  // Live (четверти)
        "HT" -> 1  // Half-time (тоже live)
        "OT" -> 1  // Overtime (live)
        "POST", "CANC", "INTR", "ABD" -> 2  // Отменено/отложено
        "FT" -> 3  // Finished
        else -> 0  // По умолчанию - upcoming
    }
}

/**
 * Извлечь номер текущей четверти из статуса (для live-матчей)
 *
 * @return Номер четверти (1-4) для live-матчей, 2 для HT, 5 для OT, null для остальных
 *
 * Примеры:
 * - "Q1" → 1
 * - "Q3" → 3
 * - "HT" → 2 (half-time после 2-й четверти)
 * - "OT" → 5 (overtime)
 * - "FT" → null
 */
fun StatusDto.toCurrentQuarter(): Int? {
    return when (short.uppercase()) {
        "Q1" -> 1
        "Q2" -> 2
        "HT" -> 2  // Half-time после 2-й четверти
        "Q3" -> 3
        "Q4" -> 4
        "OT" -> 5  // Overtime
        else -> null
    }
}

// ============================================================
// КОНВЕРТАЦИЯ КОМАНД (BasketballTeamDto → HomeTeam/AwayTeam для MatchDetails)
// ============================================================

/**
 * Конвертировать Basketball команду в HomeTeam для MatchDetailsModel
 *
 * API-Basketball предоставляет ограниченную информацию о команде (id, name, logo),
 * дополнительные поля заполняются дефолтными значениями
 *
 * ВАЖНО: Эта функция возвращает тип из пакета matchdetails,
 * в отличие от аналогичной функции в ApiBasketballMappers (пакет matches)
 */
private fun BasketballTeamDto.toHomeTeamForMatchDetails(countryDto: BasketballCountryDto): HomeTeam {
    return HomeTeam(
        team_id = id,
        name = name,
        common_name = name,  // API-Basketball не различает name и common_name
        short_code = name.take(3).uppercase(),  // Генерируем сокращение из первых 3 букв
        logo = logo ?: "",
        country = countryDto.toCountryForMatchDetails()
    )
}

/**
 * Конвертировать Basketball команду в AwayTeam для MatchDetailsModel
 *
 * Аналогично toHomeTeamForMatchDetails(), но для гостевой команды
 *
 * ВАЖНО: Эта функция возвращает тип из пакета matchdetails
 */
private fun BasketballTeamDto.toAwayTeamForMatchDetails(countryDto: BasketballCountryDto): AwayTeam {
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
 * Конвертировать Basketball страну в Country для MatchDetailsModel
 *
 * API-Basketball предоставляет (id, name, code), остальные поля заполняются дефолтами
 *
 * ВАЖНО: Эта функция возвращает тип из пакета matchdetails
 */
private fun BasketballCountryDto.toCountryForMatchDetails(): Country {
    return Country(
        country_id = id ?: 0,
        name = name ?: "",
        country_code = code ?: "",
        continent = ""  // API-Basketball не предоставляет информацию о континенте
    )
}

// ============================================================
// СТАТИСТИКА МАТЧА (BasketballScoresDto → MatchStatistic)
// ============================================================

/**
 * Конвертировать счёт по четвертям в список MatchStatistic
 *
 * В Basketball "статистикой" матча является счёт по четвертям (Q1-Q4, OT, Total).
 * Создаём 2 элемента: для домашней и гостевой команды.
 *
 * Каждая четверть представляется как отдельный показатель в модели статистики.
 * Это позволяет использовать существующую структуру MatchStatistic без изменений.
 *
 * Маппинг полей:
 * - goals → total (общий счёт)
 * - attacks → quarter_1
 * - dangerous_attacks → quarter_2
 * - ball_safe → quarter_3
 * - fouls → quarter_4
 * - corners → over_time
 *
 * @param teams Информация о командах (для получения ID и названий)
 * @return Список из 2 элементов (home и away статистика)
 */
fun BasketballScoresDto.toMatchStatistics(teams: BasketballTeamsDto): List<MatchStatistic> {
    val homeStats = home.toMatchStatistic(teams.home)
    val awayStats = away.toMatchStatistic(teams.away)

    return listOf(homeStats, awayStats)
}

/**
 * Конвертировать счёт команды в MatchStatistic
 *
 * Основные показатели:
 * - goals (очки/points) — общий счёт команды (total)
 * - attacks → quarter_1 (счёт в 1-й четверти)
 * - dangerous_attacks → quarter_2 (счёт во 2-й четверти)
 * - ball_safe → quarter_3 (счёт в 3-й четверти)
 * - fouls → quarter_4 (счёт в 4-й четверти)
 * - corners → over_time (счёт в овертайме)
 * - Остальные поля заполняются нулями (не применимо к Basketball)
 *
 * @param team Информация о команде
 * @return MatchStatistic для отображения в UI
 */
fun ScoreDetailDto.toMatchStatistic(team: BasketballTeamDto): MatchStatistic {
    return MatchStatistic(
        team_id = team.id,
        team_name = team.name,

        // Основные показатели Basketball
        goals = total ?: 0,  // Используем goals для хранения общего количества очков

        // Детализация по четвертям (используем неиспользуемые в Basketball поля)
        attacks = quarter_1 ?: 0,           // Q1 score
        dangerous_attacks = quarter_2 ?: 0, // Q2 score
        ball_safe = quarter_3 ?: 0,         // Q3 score
        fouls = quarter_4 ?: 0,             // Q4 score (note: это не фолы!)
        corners = over_time ?: 0,           // Overtime score

        // Остальные показатели не применимы к Basketball, заполняем нулями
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

// ============================================================
// MOCK-СОБЫТИЯ (GameResponse → List<MatchEvent>)
// ============================================================

/**
 * Генерировать mock-события на основе счёта по четвертям
 *
 * API-Basketball не предоставляет реальные события матча.
 * Поэтому генерируем упрощённые события для демонстрации функционала UI.
 *
 * Логика генерации:
 * - Для каждой четверти, где команда набрала очки (score > 0),
 *   создаём событие "Points scored in Q1/Q2/Q3/Q4"
 * - Для овертайма создаём отдельное событие
 * - Если score > 10, указываем количество в описании
 *
 * @return Список mock-событий для отображения в UI
 *
 * ВАЖНО: Это временное решение для демонстрации.
 * В будущем можно заменить на реальные события, если API добавит такой эндпоинт.
 */
fun GameResponse.toMockMatchEvents(): List<MatchEvent> {
    val events = mutableListOf<MatchEvent>()

    // Домашняя команда - четверти
    scores.home.quarter_1?.let { if (it > 0) events.add(createQuarterEvent(1, teams.home, it)) }
    scores.home.quarter_2?.let { if (it > 0) events.add(createQuarterEvent(2, teams.home, it)) }
    scores.home.quarter_3?.let { if (it > 0) events.add(createQuarterEvent(3, teams.home, it)) }
    scores.home.quarter_4?.let { if (it > 0) events.add(createQuarterEvent(4, teams.home, it)) }
    scores.home.over_time?.let { if (it > 0) events.add(createOvertimeEvent(teams.home, it)) }

    // Гостевая команда - четверти
    scores.away.quarter_1?.let { if (it > 0) events.add(createQuarterEvent(1, teams.away, it)) }
    scores.away.quarter_2?.let { if (it > 0) events.add(createQuarterEvent(2, teams.away, it)) }
    scores.away.quarter_3?.let { if (it > 0) events.add(createQuarterEvent(3, teams.away, it)) }
    scores.away.quarter_4?.let { if (it > 0) events.add(createQuarterEvent(4, teams.away, it)) }
    scores.away.over_time?.let { if (it > 0) events.add(createOvertimeEvent(teams.away, it)) }

    // Сортируем события по четвертям (minute поле используем как номер четверти)
    return events.sortedBy { it.minute }
}

/**
 * Создать событие для четверти
 *
 * @param quarter Номер четверти (1-4)
 * @param team Команда, которая набрала очки
 * @param points Количество очков в данной четверти
 * @return MatchEvent для отображения в UI
 */
private fun createQuarterEvent(quarter: Int, team: BasketballTeamDto, points: Int): MatchEvent {
    return MatchEvent(
        minute = quarter,  // Используем номер четверти как "минуту"
        extra_minute = 0,
        team_id = team.id,
        type = "points",  // Специальный тип для Basketball
        player_id = 0,
        player_name = team.name,
        related_player_id = 0,
        related_player_name = "",
        own_goal = false,
        penalty = false,
        result = "$points points in Q$quarter",
        reason = "Quarter $quarter",
        injured = ""
    )
}

/**
 * Создать событие для овертайма
 *
 * @param team Команда, которая набрала очки в овертайме
 * @param points Количество очков в овертайме
 * @return MatchEvent для отображения в UI
 */
private fun createOvertimeEvent(team: BasketballTeamDto, points: Int): MatchEvent {
    return MatchEvent(
        minute = 5,  // OT как "5-я четверть"
        extra_minute = 0,
        team_id = team.id,
        type = "points",
        player_id = 0,
        player_name = team.name,
        related_player_id = 0,
        related_player_name = "",
        own_goal = false,
        penalty = false,
        result = "$points points in OT",
        reason = "Overtime",
        injured = ""
    )
}
