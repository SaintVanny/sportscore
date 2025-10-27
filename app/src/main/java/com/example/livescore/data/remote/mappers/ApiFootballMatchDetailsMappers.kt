package com.example.livescore.data.remote.mappers

import com.example.livescore.data.remote.dto.apifootball.*
import com.example.livescore.data.remote.dto.matchdetails.*

/**
 * Мапперы для конвертации детальной информации о матче из API-Football v3
 *
 * Преобразуют данные из трёх endpoints:
 * - /fixtures/statistics → MatchStatistic
 * - /fixtures/events → MatchEvent
 * - /fixtures/lineups → Lineup
 *
 * В модели данных, используемые в приложении (domain/dto/matchdetails)
 */

// ============================================================
// СТАТИСТИКА МАТЧА (Statistics)
// ============================================================

/**
 * Конвертировать FixtureStatisticsResponse в List<MatchStatistic>
 *
 * API-Football v3 возвращает массив из 2 элементов (home team и away team),
 * каждый содержит массив статистических показателей в формате type-value
 *
 * @return Список статистики для каждой команды (обычно 2 элемента)
 */
fun FixtureStatisticsResponse.toMatchStatistics(): List<MatchStatistic> {
    return response.map { teamStats ->
        teamStats.toMatchStatistic()
    }
}

/**
 * Конвертировать статистику одной команды в MatchStatistic
 *
 * API-Football возвращает статистику в виде массива объектов {type, value},
 * где type - название показателя, value - значение (Int, String "65%", или null)
 *
 * Мапим эти показатели в конкретные поля MatchStatistic
 */
private fun TeamStatisticsDto.toMatchStatistic(): MatchStatistic {
    // Создаём Map для быстрого доступа к значениям по названию
    val statsMap = statistics.associate { it.type to it.value }

    /**
     * Вспомогательная функция для безопасного извлечения Int значения
     *
     * API-Football может вернуть null или String (например "65%"),
     * поэтому обрабатываем все варианты
     */
    fun getIntValue(key: String): Int {
        return when (val value = statsMap[key]) {
            is Int -> value
            is String -> value.replace("%", "").toIntOrNull() ?: 0
            else -> 0
        }
    }

    return MatchStatistic(
        team_id = team.id,
        team_name = team.name,

        // Удары
        shots_on_target = getIntValue("Shots on Goal"),
        shots_off_target = getIntValue("Shots off Goal"),
        shots_total = getIntValue("Total Shots"),
        shots_blocked = getIntValue("Blocked Shots"),

        // Владение мячом (в процентах)
        possessionpercent = getIntValue("Ball Possession"),
        possessiontime = 0, // API-Football не предоставляет время владения

        // Передачи
        // API-Football: "Total passes", "Passes accurate", "Passes %"
        // Используем 0 по умолчанию, т.к. нет прямого соответствия полей

        // Фолы и карточки
        fouls = getIntValue("Fouls"),
        yellowcards = getIntValue("Yellow Cards"),
        redcards = getIntValue("Red Cards"),
        yellowredcards = 0, // API-Football не различает жёлто-красные

        // Угловые и офсайды
        corners = getIntValue("Corner Kicks"),
        offsides = getIntValue("Offsides"),

        // Сейвы вратаря
        ball_safe = getIntValue("Goalkeeper Saves"),

        // Атаки
        attacks = 0, // API-Football не предоставляет общее кол-во атак
        dangerous_attacks = 0,

        // Удары из/вне штрафной
        goal_attempts = getIntValue("Shots insidebox") + getIntValue("Shots outsidebox"),

        // Остальные показатели (не предоставляются API-Football v3)
        goals = 0, // Голы берутся из основного объекта fixture
        penalties = 0,
        free_kick = 0,
        goal_kick = 0,
        throw_in = 0,
        substitutions = 0,
        injuries = 0
    )
}

// ============================================================
// СОБЫТИЯ МАТЧА (Events)
// ============================================================

/**
 * Конвертировать FixtureEventsResponse в List<MatchEvent>
 *
 * API-Football v3 возвращает массив всех событий матча в хронологическом порядке
 *
 * Типы событий:
 * - "Goal" (detail: "Normal Goal", "Own Goal", "Penalty", etc.)
 * - "Card" (detail: "Yellow Card", "Red Card")
 * - "subst" (замена)
 * - "Var" (VAR решение)
 *
 * @return Список событий матча
 */
fun FixtureEventsResponse.toMatchEvents(): List<MatchEvent> {
    return response.map { event ->
        event.toMatchEvent()
    }
}

/**
 * Конвертировать одно событие в MatchEvent
 *
 * Маппинг полей:
 * - time.elapsed → minute
 * - time.extra → extra_minute
 * - team.id → team_id
 * - player → player_id, player_name
 * - assist → related_player_id, related_player_name (для голов)
 * - type → type ("goal", "card", "subst")
 * - detail → используется для определения own_goal, penalty
 */
private fun EventDto.toMatchEvent(): MatchEvent {
    // Определяем, является ли гол автоголом
    val isOwnGoal = detail.contains("Own Goal", ignoreCase = true)

    // Определяем, является ли гол пенальти
    val isPenalty = detail.contains("Penalty", ignoreCase = true)

    // Определяем тип события в формате старого API
    // ВАЖНО: UI компоненты ожидают конкретные типы (yellowcard, redcard, а не card)
    val eventType = when (type.lowercase()) {
        "goal" -> "goal"
        "card" -> {
            // Различаем жёлтые и красные карточки по detail
            when {
                detail.contains("Yellow Card", ignoreCase = true) -> "yellowcard"
                detail.contains("Red Card", ignoreCase = true) -> "redcard"
                else -> "card" // fallback на случай других типов карточек
            }
        }
        "subst" -> "substitution"
        "var" -> "var"
        else -> type.lowercase()
    }

    return MatchEvent(
        minute = time.elapsed,
        extra_minute = time.extra ?: 0,
        team_id = team.id,
        type = eventType,

        // Основной игрок
        player_id = player.id ?: 0,
        player_name = player.name ?: "Unknown Player",

        // Связанный игрок (ассистент для голов, входящий игрок для замен)
        related_player_id = assist.id ?: 0,
        related_player_name = assist.name ?: "",

        // Флаги
        own_goal = isOwnGoal,
        penalty = isPenalty,

        // Результат/причина (детали события)
        result = detail,
        reason = comments ?: "",

        // Травма (информация не предоставляется API-Football v3)
        injured = ""
    )
}

// ============================================================
// СОСТАВЫ КОМАНД (Lineups)
// ============================================================

/**
 * Конвертировать FixtureLineupsResponse в List<Lineup>
 *
 * API-Football v3 возвращает массив из 2 элементов (home team и away team),
 * каждый содержит:
 * - Тренера
 * - Схему расстановки (formation)
 * - Основной состав (startXI, 11 игроков)
 * - Запасных (substitutes)
 *
 * @return Список составов для каждой команды (обычно 2 элемента)
 */
fun FixtureLineupsResponse.toLineups(): List<Lineup> {
    return response.map { teamLineup ->
        teamLineup.toLineup()
    }
}

/**
 * Конвертировать состав одной команды в Lineup
 *
 * API-Football v3 предоставляет меньше информации об игроках, чем старый API,
 * поэтому используем упрощённую модель Player с дефолтными значениями
 */
private fun TeamLineupDto.toLineup(): Lineup {
    // Объединяем основной состав и запасных в один список
    val allPlayers = (startXI + substitutes).mapIndexed { index, lineupPlayer ->
        lineupPlayer.toPlayer(
            teamId = team.id,
            order = index,
            isSubstitute = index >= startXI.size // Запасные идут после основного состава
        )
    }

    return Lineup(
        team_id = team.id,
        formation = formation,
        formation_confirmed = 1, // API-Football v3 не предоставляет эту информацию, считаем подтверждённой
        players = allPlayers
    )
}

/**
 * Конвертировать игрока из состава в Player
 *
 * API-Football v3 предоставляет только базовую информацию:
 * - id, name, number, pos, photo
 * - grid (позиция на поле)
 *
 * Остальные поля (age, birthday, height, weight, country) заполняются дефолтными значениями
 */
private fun LineupPlayerDto.toPlayer(teamId: Int, order: Int, isSubstitute: Boolean): Player {
    return Player(
        player_id = player.id,
        firstname = player.name.split(" ").firstOrNull() ?: player.name,
        lastname = player.name.split(" ").drop(1).joinToString(" ").ifEmpty { "" },
        img = player.photo ?: "",

        // Детальная информация о позиции
        detailed = Detailed(
            number = player.number,
            position = player.pos, // "G", "D", "M", "F"
            order = order
        ),

        // Информация, не предоставляемая API-Football v3 в lineups
        // Используем дефолтные значения
        age = 0,
        birthday = "",
        height = 0,
        weight = 0,
        country = Country(
            country_id = 0,
            name = "",
            country_code = "",
            continent = ""
        )
    )
}

