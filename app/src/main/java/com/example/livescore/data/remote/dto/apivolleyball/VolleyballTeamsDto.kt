package com.example.livescore.data.remote.dto.apivolleyball

/**
 * Пара команд в волейбольном матче
 *
 * Пример:
 * {
 *   "home": {
 *     "id": 1234,
 *     "name": "Brazil",
 *     "logo": "https://..."
 *   },
 *   "away": {
 *     "id": 5678,
 *     "name": "Poland",
 *     "logo": "https://..."
 *   }
 * }
 */
data class VolleyballTeamsDto(
    val home: VolleyballTeamDto,    // Домашняя команда
    val away: VolleyballTeamDto     // Гостевая команда
)
