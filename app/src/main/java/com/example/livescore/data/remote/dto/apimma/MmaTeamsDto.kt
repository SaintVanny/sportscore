package com.example.livescore.data.remote.dto.apimma

/**
 * Бойцы MMA (представлены как "teams" в API)
 *
 * Несмотря на название "teams", в MMA это два отдельных бойца.
 * API использует терминологию "home" и "away" для унификации со другими видами спорта.
 *
 * Пример:
 * {
 *   "home": {
 *     "id": 691,
 *     "name": "Khabib Nurmagomedov",
 *     "logo": "https://media.api-sports.io/mma/fighters/691.png"
 *   },
 *   "away": {
 *     "id": 584,
 *     "name": "Conor McGregor",
 *     "logo": "https://media.api-sports.io/mma/fighters/584.png"
 *   }
 * }
 */
data class MmaTeamsDto(
    val home: MmaFighterDto,  // Первый боец (условно "home")
    val away: MmaFighterDto   // Второй боец (условно "away")
)
