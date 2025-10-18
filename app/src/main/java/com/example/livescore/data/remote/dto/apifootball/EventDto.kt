package com.example.livescore.data.remote.dto.apifootball

/**
 * События матча (голы, карточки, замены)
 */
data class EventDto(
    val time: EventTimeDto,     // Время события
    val team: EventTeamDto,     // Команда
    val player: EventPlayerDto, // Игрок
    val assist: EventPlayerDto, // Ассистент (для голов)
    val type: String,           // Тип события ("Goal", "Card", "subst")
    val detail: String,         // Детали ("Yellow Card", "Red Card", "Normal Goal", и т.д.)
    val comments: String?       // Комментарии
)

/**
 * Время события
 */
data class EventTimeDto(
    val elapsed: Int,   // Минута события
    val extra: Int?     // Дополнительное время
)

/**
 * Команда в событии
 */
data class EventTeamDto(
    val id: Int,        // ID команды
    val name: String,   // Название команды
    val logo: String    // Логотип команды
)

/**
 * Игрок в событии
 */
data class EventPlayerDto(
    val id: Int?,       // ID игрока (nullable для некоторых событий)
    val name: String?   // Имя игрока (nullable)
)
