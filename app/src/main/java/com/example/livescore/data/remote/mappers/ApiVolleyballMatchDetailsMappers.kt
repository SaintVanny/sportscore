package com.example.livescore.data.remote.mappers

import com.example.livescore.data.remote.dto.apivolleyball.*
import com.example.livescore.data.remote.dto.matchdetails.*
import com.example.livescore.domain.models.MatchDetailsModel

/**
 * Мапперы для конвертации детальной информации о Volleyball матче из API-Volleyball v1
 *
 * Преобразуют данные из эндпоинта /games?id={id} в модели приложения:
 * - GameResponse → MatchDetailsModel
 * - VolleyballPeriodsDto → List<MatchStatistic> (сеты как статистика)
 * - GameResponse → List<MatchEvent> (mock-события на основе счёта)
 * - StatusDto → status_code (для определения live-статуса)
 *
 * ВАЖНО: API-Volleyball предоставляет ограниченную информацию:
 * - scores: количество выигранных сетов (home/away)
 * - periods: детали очков по каждому сету (first-fifth)
 * - Составы обычно недоступны (возвращаем null)
 * - Детальная статистика матча недоступна (генерируем на основе сетов)
 */

// ============================================================
// БАЗОВАЯ КОНВЕРТАЦИЯ ИГРЫ (GameResponse → MatchDetailsModel)
// ============================================================

/**
 * Конвертировать Volleyball игру в MatchDetailsModel
 *
 * Преобразует ответ от API-Volleyball в унифицированную модель приложения.
 * Заполняет доступные поля, остальные оставляет пустыми/null.
 *
 * @return MatchDetailsModel с заполненными данными о матче
 *
 * Пример использования:
 * ```
 * val gameResponse = apiVolleyballApi.getGameById(12345).response.firstOrNull()
 * val matchDetails = gameResponse?.toMatchDetailsModel()
 * ```
 */
fun GameResponse.toMatchDetailsModel(): MatchDetailsModel {
    return MatchDetailsModel(
        match_id = id,
        match_start = "$date $time",  // "2025-10-26 14:00"
        match_start_iso = date,       // "2025-10-26"
        status = status.long,          // "Set 3", "Game Finished", "Not Started"
        status_code = status.toStatusCode(),  // 0 = upcoming, 1 = live, 3 = finished
        minute = status.toCurrentSet(),       // Текущий сет (для live) или null

        // Команды
        home_team = teams.home.toHomeTeamForMatchDetails(country),
        away_team = teams.away.toAwayTeamForMatchDetails(country),

        // Статистика (счёт по сетам)
        match_statistics = periods?.toMatchStatistics(teams, scores) ?: emptyList(),

        // События (mock-данные на основе счёта)
        match_events = toMockMatchEvents(),

        // Составы (недоступны в API-Volleyball)
        lineups = null,

        // Лига и турнирная информация
        league_id = league.id,
        season_id = league.season,  // Volleyball API возвращает season как Int

        // Дополнительная информация
        referee_id = null,
        venue = null,  // API-Volleyball не предоставляет venue в /games endpoint
        round = week?.let {
            Round(
                is_current = 0,
                name = it,
                round_id = 0
            )
        },
        group = null,
        stage = stage?.let {
            Stage(
                name = it,
                stage_id = 0
            )
        },
        stats = null
    )
}

// ============================================================
// КОНВЕРТАЦИЯ СТАТУСА (StatusDto → status_code)
// ============================================================

/**
 * Конвертировать Volleyball статус в числовой код для унификации с другими видами спорта
 *
 * Маппинг:
 * - NS (Not Started) → 0
 * - S1, S2, S3, S4, S5 (Sets 1-5) → 1 (live)
 * - POST, CANC, INTR, ABD → 2 (отменено/отложено)
 * - FT (Finished) → 3
 * - AW (Awarded) → 3 (считаем завершённым)
 *
 * @return Числовой код статуса для логики приложения
 */
fun StatusDto.toStatusCode(): Int {
    return when (short?.uppercase()) {
        "NS" -> 0  // Upcoming
        "S1", "S2", "S3", "S4", "S5" -> 1  // Live (сеты)
        "POST", "CANC", "INTR", "ABD" -> 2  // Отменено/отложено
        "FT", "AW" -> 3  // Finished (обычный/awarded)
        else -> 0  // По умолчанию - upcoming
    }
}

/**
 * Извлечь номер текущего сета из статуса (для live-матчей)
 *
 * @return Номер сета (1-5) для live-матчей, null для остальных
 *
 * Примеры:
 * - "S1" → 1
 * - "S3" → 3
 * - "S5" → 5
 * - "FT" → null
 * - "NS" → null
 */
fun StatusDto.toCurrentSet(): Int? {
    return when (short?.uppercase()) {
        "S1" -> 1
        "S2" -> 2
        "S3" -> 3
        "S4" -> 4
        "S5" -> 5
        else -> null
    }
}

// ============================================================
// КОНВЕРТАЦИЯ КОМАНД (VolleyballTeamDto → HomeTeam/AwayTeam для MatchDetails)
// ============================================================

/**
 * Конвертировать Volleyball команду в HomeTeam для MatchDetailsModel
 *
 * API-Volleyball предоставляет ограниченную информацию о команде (id, name, logo),
 * дополнительные поля заполняются дефолтными значениями
 *
 * ВАЖНО: Эта функция возвращает тип из пакета matchdetails,
 * в отличие от аналогичной функции в ApiVolleyballMappers (пакет matches)
 */
private fun VolleyballTeamDto.toHomeTeamForMatchDetails(countryDto: VolleyballCountryDto): HomeTeam {
    return HomeTeam(
        team_id = id,
        name = name ?: "Unknown",
        common_name = name ?: "Unknown",  // API-Volleyball не различает name и common_name
        short_code = (name ?: "UNK").take(3).uppercase(),  // Генерируем сокращение из первых 3 букв
        logo = logo ?: "",
        country = countryDto.toCountryForMatchDetails()
    )
}

/**
 * Конвертировать Volleyball команду в AwayTeam для MatchDetailsModel
 *
 * Аналогично toHomeTeamForMatchDetails(), но для гостевой команды
 *
 * ВАЖНО: Эта функция возвращает тип из пакета matchdetails
 */
private fun VolleyballTeamDto.toAwayTeamForMatchDetails(countryDto: VolleyballCountryDto): AwayTeam {
    return AwayTeam(
        team_id = id,
        name = name ?: "Unknown",
        common_name = name ?: "Unknown",
        short_code = (name ?: "UNK").take(3).uppercase(),
        logo = logo ?: "",
        country = countryDto.toCountryForMatchDetails()
    )
}

/**
 * Конвертировать Volleyball страну в Country для MatchDetailsModel
 *
 * API-Volleyball предоставляет (id, name, code), остальные поля заполняются дефолтами
 *
 * ВАЖНО: Эта функция возвращает тип из пакета matchdetails
 */
private fun VolleyballCountryDto.toCountryForMatchDetails(): Country {
    return Country(
        country_id = id ?: 0,
        name = name ?: "",
        country_code = code ?: "",
        continent = ""  // API-Volleyball не предоставляет информацию о континенте
    )
}

// ============================================================
// СТАТИСТИКА МАТЧА (VolleyballPeriodsDto → MatchStatistic)
// ============================================================

/**
 * Конвертировать счёт по сетам в список MatchStatistic
 *
 * В Volleyball "статистикой" матча является счёт по сетам (Sets 1-5).
 * Создаём 2 элемента: для домашней и гостевой команды.
 *
 * Каждый сет представляется как отдельный показатель в модели статистики.
 * Это позволяет использовать существующую структуру MatchStatistic без изменений.
 *
 * ВАЖНО: periods содержит объекты PeriodScoreDto с прямым доступом к home/away очкам,
 * в отличие от Hockey где это строки формата "X-Y"
 *
 * Маппинг полей (переиспользуем существующие поля):
 * - goals → total (общее количество выигранных сетов из scores)
 * - attacks → set_1_points (очки в 1-м сете)
 * - dangerous_attacks → set_2_points (очки во 2-м сете)
 * - ball_safe → set_3_points (очки в 3-м сете)
 * - fouls → set_4_points (очки в 4-м сете, переиспользуем поле fouls)
 * - corners → set_5_points (очки в 5-м сете, переиспользуем поле corners)
 *
 * @param teams Информация о командах (для получения ID и названий)
 * @param scores Общий счёт (количество выигранных сетов home, away)
 * @return Список из 2 элементов (home и away статистика)
 */
fun VolleyballPeriodsDto.toMatchStatistics(
    teams: VolleyballTeamsDto,
    scores: VolleyballScoresDto
): List<MatchStatistic> {
    val homeStats = toMatchStatisticForTeam(teams.home, scores.home ?: 0, isHome = true)
    val awayStats = toMatchStatisticForTeam(teams.away, scores.away ?: 0, isHome = false)

    return listOf(homeStats, awayStats)
}

/**
 * Конвертировать счёт команды в MatchStatistic
 *
 * Извлекает очки команды из каждого сета и заполняет MatchStatistic модель
 *
 * Основные показатели:
 * - goals (голы/points) — общее количество выигранных сетов (total)
 * - attacks → set_1_points (очки в 1-м сете)
 * - dangerous_attacks → set_2_points (очки во 2-м сете)
 * - ball_safe → set_3_points (очки в 3-м сете)
 * - fouls → set_4_points (очки в 4-м сете, note: это не фолы!)
 * - corners → set_5_points (очки в 5-м сете)
 * - Остальные поля заполняются нулями (не применимо к Volleyball)
 *
 * @param team Информация о команде
 * @param totalSetsWon Общее количество выигранных сетов командой (из scores)
 * @param isHome true если домашняя команда, false для гостей
 * @return MatchStatistic для отображения в UI
 */
private fun VolleyballPeriodsDto.toMatchStatisticForTeam(
    team: VolleyballTeamDto,
    totalSetsWon: Int,
    isHome: Boolean
): MatchStatistic {
    return MatchStatistic(
        team_id = team.id,
        team_name = team.name ?: "Unknown",

        // Основные показатели Volleyball
        goals = totalSetsWon,  // Используем goals для хранения общего количества выигранных сетов

        // Детализация по сетам (очки в каждом сете)
        attacks = getSetPoints(first, isHome),           // Set 1 points
        dangerous_attacks = getSetPoints(second, isHome), // Set 2 points
        ball_safe = getSetPoints(third, isHome),         // Set 3 points
        fouls = getSetPoints(fourth, isHome),            // Set 4 points (note: переиспользуем fouls!)
        corners = getSetPoints(fifth, isHome),           // Set 5 points (note: переиспользуем corners!)

        // Остальные показатели не применимы к Volleyball, заполняем нулями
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
 * Получить очки команды в конкретном сете
 *
 * API-Volleyball возвращает счёт каждого сета как объект PeriodScoreDto,
 * где home - очки домашней команды, away - очки гостевой команды
 *
 * @param setScore Объект PeriodScoreDto с очками обеих команд или null
 * @param isHome true для домашней команды (берём home), false для гостевой (берём away)
 * @return Числовые очки или 0 если сета не было
 *
 * Примеры:
 * - getSetPoints(PeriodScoreDto(home=25, away=21), true) → 25
 * - getSetPoints(PeriodScoreDto(home=25, away=21), false) → 21
 * - getSetPoints(null, true) → 0
 */
private fun getSetPoints(setScore: PeriodScoreDto?, isHome: Boolean): Int {
    if (setScore == null) return 0
    return if (isHome) {
        setScore.home ?: 0
    } else {
        setScore.away ?: 0
    }
}

// ============================================================
// MOCK-СОБЫТИЯ (GameResponse → List<MatchEvent>)
// ============================================================

/**
 * Генерировать mock-события на основе счёта по сетам
 *
 * API-Volleyball не предоставляет реальные события матча через /games endpoint.
 * Поэтому генерируем упрощённые события для демонстрации функционала UI.
 *
 * Логика генерации:
 * - Для каждого сыгранного сета создаём событие с результатом
 * - Указываем победителя сета и итоговый счёт
 * - События сортируются по номеру сета
 *
 * @return Список mock-событий для отображения в UI
 *
 * ВАЖНО: Это временное решение для демонстрации.
 * В будущем можно использовать реальные события если API будет предоставлять такой endpoint.
 */
fun GameResponse.toMockMatchEvents(): List<MatchEvent> {
    val events = mutableListOf<MatchEvent>()

    periods?.let { p ->
        // Сет 1
        p.first?.let { set ->
            if (set.home != null && set.away != null) {
                events.add(createSetEvent(1, teams.home, teams.away, set.home, set.away))
            }
        }

        // Сет 2
        p.second?.let { set ->
            if (set.home != null && set.away != null) {
                events.add(createSetEvent(2, teams.home, teams.away, set.home, set.away))
            }
        }

        // Сет 3
        p.third?.let { set ->
            if (set.home != null && set.away != null) {
                events.add(createSetEvent(3, teams.home, teams.away, set.home, set.away))
            }
        }

        // Сет 4
        p.fourth?.let { set ->
            if (set.home != null && set.away != null) {
                events.add(createSetEvent(4, teams.home, teams.away, set.home, set.away))
            }
        }

        // Сет 5
        p.fifth?.let { set ->
            if (set.home != null && set.away != null) {
                events.add(createSetEvent(5, teams.home, teams.away, set.home, set.away))
            }
        }
    }

    // Сортируем события по номеру сета (minute поле используем как номер сета)
    return events.sortedBy { it.minute }
}

/**
 * Создать событие для сета
 *
 * @param setNumber Номер сета (1-5)
 * @param homeTeam Домашняя команда
 * @param awayTeam Гостевая команда
 * @param homePoints Очки домашней команды в данном сете
 * @param awayPoints Очки гостевой команды в данном сете
 * @return MatchEvent для отображения в UI
 */
private fun createSetEvent(
    setNumber: Int,
    homeTeam: VolleyballTeamDto,
    awayTeam: VolleyballTeamDto,
    homePoints: Int,
    awayPoints: Int
): MatchEvent {
    val winner = if (homePoints > awayPoints) homeTeam else awayTeam
    val winnerPoints = if (homePoints > awayPoints) homePoints else awayPoints
    val loserPoints = if (homePoints > awayPoints) awayPoints else homePoints

    return MatchEvent(
        minute = setNumber,  // Используем номер сета как "минуту"
        extra_minute = 0,
        team_id = winner.id,
        type = "set_won",  // Тип события для Volleyball
        player_id = 0,
        player_name = winner.name ?: "Unknown",
        related_player_id = 0,
        related_player_name = "",
        own_goal = false,
        penalty = false,
        result = "Set $setNumber: $winnerPoints-$loserPoints",
        reason = "Set $setNumber completed",
        injured = ""
    )
}
