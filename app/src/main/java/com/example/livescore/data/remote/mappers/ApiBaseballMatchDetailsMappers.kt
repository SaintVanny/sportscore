package com.example.livescore.data.remote.mappers

import com.example.livescore.data.remote.dto.apibaseball.*
import com.example.livescore.data.remote.dto.matchdetails.*
import com.example.livescore.domain.models.MatchDetailsModel

/**
 * Мапперы для конвертации детальной информации о Baseball матче из API-Baseball v1
 *
 * Преобразуют данные из эндпоинта /games?id={id} в модели приложения:
 * - GameResponse → MatchDetailsModel
 * - BaseballScoresDto → List<MatchStatistic> (иннинги как статистика)
 * - GameResponse → List<MatchEvent> (mock-события на основе счёта)
 * - StatusDto → status_code (для определения live-статуса)
 *
 * ВАЖНО: API-Baseball не предоставляет детальную статистику матча, события или составы.
 * Поэтому используем адаптированный подход:
 * - Счёт по иннингам представляется как "статистика"
 * - Mock-события генерируются на основе счёта
 * - Составы возвращаются пустыми (null)
 */

// ============================================================
// БАЗОВАЯ КОНВЕРТАЦИЯ ИГРЫ (Game → MatchDetailsModel)
// ============================================================

/**
 * Конвертировать Baseball игру в MatchDetailsModel
 *
 * Преобразует ответ от API-Baseball в унифицированную модель приложения.
 * Заполняет доступные поля, остальные оставляет пустыми/null.
 *
 * @return MatchDetailsModel с заполненными данными о матче
 *
 * Пример использования:
 * ```
 * val gameResponse = apiBaseballApi.getGameById(59647).response.firstOrNull()
 * val matchDetails = gameResponse?.toMatchDetailsModel()
 * ```
 */
fun GameResponse.toMatchDetailsModel(): MatchDetailsModel {
    return MatchDetailsModel(
        match_id = id,
        match_start = date,  // ISO 8601 формат
        match_start_iso = date,
        status = status.long,  // "Not Started", "Inning 5", "Finished"
        status_code = status.toStatusCode(),  // 0 = upcoming, 1 = live, 3 = finished
        minute = status.toCurrentInning(),  // Текущий иннинг (для live) или null

        // Команды
        home_team = teams.home.toHomeTeamForMatchDetails(country),
        away_team = teams.away.toAwayTeamForMatchDetails(country),

        // Статистика (счёт по иннингам)
        match_statistics = scores?.toMatchStatistics(teams) ?: emptyList(),

        // События (mock-данные на основе счёта)
        match_events = toMockMatchEvents(),

        // Составы (недоступны в API-Baseball)
        lineups = null,

        // Лига и турнирная информация
        league_id = league.id,
        season_id = null,  // API-Baseball не возвращает season_id напрямую

        // Дополнительная информация (недоступна в API-Baseball)
        referee_id = null,
        venue = null,
        round = null,
        group = null,
        stage = null,
        stats = null
    )
}

// ============================================================
// КОНВЕРТАЦИЯ СТАТУСА (Status → status_code)
// ============================================================

/**
 * Конвертировать Baseball статус в числовой код для унификации с другими видами спорта
 *
 * Маппинг:
 * - NS (Not Started) → 0
 * - IN1 - IN9 (Innings 1-9) → 1 (live)
 * - POST, CANC, INTR, ABD → 2 (отменено/отложено)
 * - FT (Finished) → 3
 *
 * @return Числовой код статуса для логики приложения
 */
fun StatusDto.toStatusCode(): Int {
    return when (short.uppercase()) {
        "NS" -> 0  // Upcoming
        "IN1", "IN2", "IN3", "IN4", "IN5",
        "IN6", "IN7", "IN8", "IN9" -> 1  // Live (любой иннинг)
        "POST", "CANC", "INTR", "ABD" -> 2  // Отменено/отложено
        "FT" -> 3  // Finished
        else -> 0  // По умолчанию - upcoming
    }
}

/**
 * Извлечь номер текущего иннинга из статуса (для live-матчей)
 *
 * @return Номер иннинга (1-9+) для live-матчей, null для остальных
 *
 * Примеры:
 * - "IN5" → 5
 * - "IN9" → 9
 * - "FT" → null
 */
fun StatusDto.toCurrentInning(): Int? {
    if (!short.startsWith("IN", ignoreCase = true)) return null

    return short.substring(2).toIntOrNull()  // Извлекаем число после "IN"
}

// ============================================================
// КОНВЕРТАЦИЯ КОМАНД (BaseballTeamDto → HomeTeam/AwayTeam для MatchDetails)
// ============================================================

/**
 * Конвертировать Baseball команду в HomeTeam для MatchDetailsModel
 *
 * API-Baseball предоставляет ограниченную информацию о команде (id, name, logo),
 * дополнительные поля заполняются дефолтными значениями
 *
 * ВАЖНО: Эта функция возвращает тип из пакета matchdetails,
 * в отличие от аналогичной функции в ApiBaseballMappers (пакет matches)
 */
private fun BaseballTeamDto.toHomeTeamForMatchDetails(countryDto: BaseballCountryDto): HomeTeam {
    return HomeTeam(
        team_id = id,
        name = name,
        common_name = name,  // API-Baseball не различает name и common_name
        short_code = name.take(3).uppercase(),  // Генерируем сокращение из первых 3 букв
        logo = logo ?: "",
        country = countryDto.toCountryForMatchDetails()
    )
}

/**
 * Конвертировать Baseball команду в AwayTeam для MatchDetailsModel
 *
 * Аналогично toHomeTeamForMatchDetails(), но для гостевой команды
 *
 * ВАЖНО: Эта функция возвращает тип из пакета matchdetails
 */
private fun BaseballTeamDto.toAwayTeamForMatchDetails(countryDto: BaseballCountryDto): AwayTeam {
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
 * Конвертировать Baseball страну в Country для MatchDetailsModel
 *
 * API-Baseball предоставляет (id, name, code), остальные поля заполняются дефолтами
 *
 * ВАЖНО: Эта функция возвращает тип из пакета matchdetails
 */
private fun BaseballCountryDto.toCountryForMatchDetails(): Country {
    return Country(
        country_id = id ?: 0,
        name = name ?: "",
        country_code = code ?: "",
        continent = ""  // API-Baseball не предоставляет информацию о континенте
    )
}

// ============================================================
// СТАТИСТИКА МАТЧА (Scores → MatchStatistic)
// ============================================================

/**
 * Конвертировать счёт по иннингам в список MatchStatistic
 *
 * В Baseball "статистикой" матча является счёт по иннингам.
 * Создаём 2 элемента: для домашней и гостевой команды.
 *
 * Каждый иннинг представляется как отдельный показатель в модели статистики.
 * Это позволяет использовать существующую структуру MatchStatistic без изменений.
 *
 * @param teams Информация о командах (для получения ID и названий)
 * @return Список из 2 элементов (home и away статистика)
 */
fun BaseballScoresDto.toMatchStatistics(teams: BaseballTeamsDto): List<MatchStatistic> {
    val homeStats = home?.toMatchStatistic(teams.home)
    val awayStats = away?.toMatchStatistic(teams.away)

    return listOfNotNull(homeStats, awayStats)
}

/**
 * Конвертировать счёт команды в MatchStatistic
 *
 * Основные показатели:
 * - goals (раны/runs) — общий счёт команды
 * - corners (для удобства используем для хранения количества сыгранных иннингов)
 * - Остальные поля заполняются нулями (не применимо к Baseball)
 *
 * @param team Информация о команде
 * @return MatchStatistic для отображения в UI
 */
fun BaseballTeamScoreDto.toMatchStatistic(team: BaseballTeamDto): MatchStatistic {
    val inningsPlayed = innings?.count { it.value != null } ?: 0

    return MatchStatistic(
        team_id = team.id,
        team_name = team.name,

        // Основные показатели Baseball
        goals = total ?: 0,  // Используем goals для хранения общего количества ранов

        // Используем corners для хранения количества сыгранных иннингов (hack)
        corners = inningsPlayed,

        // Остальные показатели не применимы к Baseball, заполняем нулями
        attacks = 0,
        ball_safe = 0,
        dangerous_attacks = 0,
        fouls = 0,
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
 * Генерировать mock-события на основе счёта по иннингам
 *
 * API-Baseball не предоставляет реальные события матча.
 * Поэтому генерируем упрощённые события для демонстрации функционала UI.
 *
 * Логика генерации:
 * - Для каждого иннинга, где команда набрала раны (score > 0),
 *   создаём событие "Run scored"
 * - Если score > 1, указываем количество в описании
 *
 * @return Список mock-событий для отображения в UI
 *
 * ВАЖНО: Это временное решение для демонстрации.
 * В будущем можно заменить на реальные события, если API добавит такой эндпоинт.
 */
fun GameResponse.toMockMatchEvents(): List<MatchEvent> {
    val events = mutableListOf<MatchEvent>()

    scores?.home?.innings?.forEach { (inning, runs) ->
        if (runs != null && runs > 0) {
            events.add(
                MatchEvent(
                    minute = inning.toIntOrNull() ?: 0,  // Номер иннинга как "минута"
                    extra_minute = 0,
                    team_id = teams.home.id,
                    type = "run",  // Специальный тип для Baseball
                    player_id = 0,
                    player_name = teams.home.name,
                    related_player_id = 0,
                    related_player_name = "",
                    own_goal = false,
                    penalty = false,
                    result = if (runs == 1) "Run scored" else "$runs runs scored",
                    reason = "Inning $inning",
                    injured = ""
                )
            )
        }
    }

    scores?.away?.innings?.forEach { (inning, runs) ->
        if (runs != null && runs > 0) {
            events.add(
                MatchEvent(
                    minute = inning.toIntOrNull() ?: 0,
                    extra_minute = 0,
                    team_id = teams.away.id,
                    type = "run",
                    player_id = 0,
                    player_name = teams.away.name,
                    related_player_id = 0,
                    related_player_name = "",
                    own_goal = false,
                    penalty = false,
                    result = if (runs == 1) "Run scored" else "$runs runs scored",
                    reason = "Inning $inning",
                    injured = ""
                )
            )
        }
    }

    // Сортируем события по иннингам (minute)
    return events.sortedBy { it.minute }
}
