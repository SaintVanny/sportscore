package com.example.livescore.presentation.screens.favourites

import com.example.livescore.data.local.entity.FavouritePlayersEntity
import com.example.livescore.data.local.entity.FavouriteTeamsEntity
import com.example.livescore.data.local.entity.FavouriteTournamentsEntity
import com.example.livescore.domain.models.DataModel

/**
 * State для экрана Favourites
 *
 * Содержит данные для обеих секций экрана:
 * - Верхняя секция: списки избранных элементов (tournaments/teams/players)
 * - Нижняя секция: матчи, связанные с избранными элементами (Events)
 *
 * @property isLoading - флаг загрузки списков избранного
 * @property error - сообщение об ошибке для списков избранного
 *
 * @property favouriteTournaments - список избранных турниров
 * @property favouriteTeams - список избранных команд
 * @property favouritePlayers - список избранных игроков
 *
 * @property favouriteMatches - матчи с избранными элементами для секции Events
 * @property isMatchesLoading - флаг загрузки матчей
 * @property matchesError - сообщение об ошибке при загрузке матчей
 */
data class FavouritesScreenState(
    // Состояние загрузки списков избранного
    val isLoading: Boolean = false,
    val error: String = "",

    // Списки избранных элементов для верхней секции
    val favouriteTournaments: List<FavouriteTournamentsEntity> = emptyList(),
    val favouriteTeams: List<FavouriteTeamsEntity> = emptyList(),
    val favouritePlayers: List<FavouritePlayersEntity> = emptyList(),

    // Матчи с избранными элементами для нижней секции (Events)
    val favouriteMatches: List<DataModel> = emptyList(),
    val isMatchesLoading: Boolean = false,
    val matchesError: String = ""
)
