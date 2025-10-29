package com.example.livescore.util

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.Black
import com.example.livescore.R
import com.example.livescore.domain.models.SportType
import com.example.livescore.presentation.FilterContent

object Constants {
//    const val BASE_URL = "https://app.sportdataapi.com/"

//    const val API_KEY_TWO = "5854abc0-36b8-11ed-b9f8-af3e9ecb0bee"

    /** Флаг для использования mock данных вместо реального API (при недоступности сервера) */
const val USE_MOCK_DATA = false

    // === API-Football v3 Configuration ===
    const val API_FOOTBALL_BASE_URL = "https://v3.football.api-sports.io/"
    const val API_FOOTBALL_KEY = "10be7a1b020acae1b354c5b3a895b8a2"
    const val API_FOOTBALL_HEADER_KEY = "x-apisports-key"

    // === API-Basketball v1 Configuration ===
    const val API_BASKETBALL_BASE_URL = "https://v1.basketball.api-sports.io/"
    const val API_BASKETBALL_KEY = "10be7a1b020acae1b354c5b3a895b8a2" // Используем тот же ключ API-Sports
    const val API_BASKETBALL_HEADER_KEY = "x-apisports-key"

    // === API-Hockey v1 Configuration ===
    const val API_HOCKEY_BASE_URL = "https://v1.hockey.api-sports.io/"
    const val API_HOCKEY_KEY = "10be7a1b020acae1b354c5b3a895b8a2" // Используем тот же ключ API-Sports
    const val API_HOCKEY_HEADER_KEY = "x-apisports-key"

    // === API-Baseball v1.0.9 Configuration ===
    const val API_BASEBALL_BASE_URL = "https://v1.baseball.api-sports.io/"
    const val API_BASEBALL_KEY = "10be7a1b020acae1b354c5b3a895b8a2" // Используем тот же ключ API-Sports
    const val API_BASEBALL_HEADER_KEY = "x-apisports-key"

    // === API-Volleyball v1.0.1 Configuration ===
    const val API_VOLLEYBALL_BASE_URL = "https://v1.volleyball.api-sports.io/"
    const val API_VOLLEYBALL_KEY = "10be7a1b020acae1b354c5b3a895b8a2" // Используем тот же ключ API-Sports
    const val API_VOLLEYBALL_HEADER_KEY = "x-apisports-key"

    const val GET_MATCHES = "api/v1/soccer/matches"

    const val PL_ID_MATCHES = "1980"

    const val GET_MATCH_DETAILS = "api/v1/soccer/matches/{id}"

    // Navigation parameters
    const val PARAM_MATCH_ID = "id"
    const val PARAM_SPORT_TYPE = "sportType"

    const val GET_STANDINGS = "api/v1/soccer/standings"

    const val GET_ODDS = "api/v1/soccer/odds/{id}"

    const val GET_SCORERS = "api/v1/soccer/topscorers"

    const val PARAM_ODD_ID = "id"

    /** Список фильтров видов спорта для UI с привязкой к SportType */
    val FILTER_CONTENT_LIST = listOf(
        FilterContent(R.drawable.football, Color.White, R.color.pink, "Soccer", SportType.SOCCER),
        FilterContent(R.drawable.tennis, Black, R.color.white, "Baseball", SportType.BASEBALL), // todo i need to change this picture
        FilterContent(R.drawable.test, Black, R.color.white, "Basketball", SportType.BASKETBALL),
        FilterContent(R.drawable.hockey, Black, R.color.white, "Hockey", SportType.HOCKEY),
        FilterContent(R.drawable.golf, Black, R.color.white, "Volleyball", SportType.VOLLEYBALL) //todo need to change this pic to volleyball pic
    )
}
