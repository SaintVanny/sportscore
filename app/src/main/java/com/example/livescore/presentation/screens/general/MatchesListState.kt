package com.example.livescore.presentation.screens.general

import com.example.livescore.domain.models.DataModel
import com.example.livescore.domain.models.SportType

/**
 * State для экрана списка матчей
 *
 * @property isLoading - флаг загрузки данных
 * @property error - сообщение об ошибке (пустая строка = нет ошибки)
 * @property matches - список матчей для отображения
 * @property selectedSport - текущий выбранный вид спорта (по умолчанию SOCCER)
 */
data class MatchesListState(
    val isLoading: Boolean = false,
    val error: String = "",
    val matches: List<DataModel> = emptyList(),
    val selectedSport: SportType = SportType.SOCCER
)
