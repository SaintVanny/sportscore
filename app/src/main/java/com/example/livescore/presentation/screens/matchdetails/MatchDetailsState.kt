package com.example.livescore.presentation.screens.matchdetails

import com.example.livescore.domain.models.MatchDetailsModel
import com.example.livescore.domain.models.OddsModel
import com.example.livescore.domain.models.SportType

data class MatchDetailsState(
    val isLoading: Boolean = false,
    val error: String = "",
    val matchdetails: MatchDetailsModel? = null,
    val odds: OddsModel? = null,
    val sportType: SportType? = null  // Тип спорта для динамического отображения UI
)
