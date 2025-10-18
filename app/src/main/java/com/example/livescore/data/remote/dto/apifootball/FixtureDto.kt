package com.example.livescore.data.remote.dto.apifootball

/**
 * Информация о fixture (матче)
 */
data class FixtureDto(
    val id: Int,                    // ID матча
    val referee: String?,           // Судья (nullable)
    val timezone: String,           // Часовой пояс
    val date: String,               // Дата в ISO формате
    val timestamp: Long,            // Unix timestamp
    val periods: PeriodsDto,        // Периоды матча
    val venue: VenueDto?,           // Стадион (nullable)
    val status: StatusDto           // Статус матча (live, finished, и т.д.)
)

/**
 * Периоды матча (время начала каждого тайма)
 */
data class PeriodsDto(
    val first: Long?,   // Timestamp начала первого тайма
    val second: Long?   // Timestamp начала второго тайма
)

/**
 * Стадион
 */
data class VenueDto(
    val id: Int?,       // ID стадиона
    val name: String?,  // Название стадиона
    val city: String?   // Город
)

/**
 * Статус матча
 */
data class StatusDto(
    val long: String,   // Полное название статуса ("First Half", "Second Half", и т.д.)
    val short: String,  // Короткое обозначение ("1H", "2H", "FT", и т.д.)
    val elapsed: Int?,  // Прошедшие минуты (null если матч не начался)
    val extra: Int?     // Дополнительное время
)
