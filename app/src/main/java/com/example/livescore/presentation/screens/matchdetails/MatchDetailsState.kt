package com.example.livescore.presentation.screens.matchdetails

import com.example.livescore.domain.models.*

data class MatchDetailsState(
    val isLoading: Boolean = false,
    val error: String = "",
    val matchdetails: MatchDetailsModel? = null,
    val odds: OddsModel? = null,
    val sportType: SportType? = null,  // Тип спорта для динамического отображения UI

    // Volleyball-специфичные данные
    val volleyballH2H: List<DataModel>? = null,
    val volleyballH2HLoading: Boolean = false,
    val volleyballH2HError: String = "",

    val volleyballStandings: List<VolleyballStandingsGroup>? = null,
    val volleyballStandingsLoading: Boolean = false,
    val volleyballStandingsError: String = "",

    val volleyballTeamStats: VolleyballTeamStatsModel? = null,
    val volleyballTeamStatsLoading: Boolean = false,
    val volleyballTeamStatsError: String = ""
)
