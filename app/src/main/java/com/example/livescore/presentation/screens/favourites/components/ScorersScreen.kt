package com.example.livescore.presentation.screens.favourites.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.livescore.R
import com.example.livescore.presentation.screens.favourites.FavouriteTab
import com.example.livescore.presentation.screens.favourites.FavouritesViewModel

/**
 * Экран Favourites с тремя табами (Tournaments, Players, Teams)
 * и разделением на две секции:
 * - Верхняя: список избранных элементов
 * - Нижняя: матчи с избранными элементами (Events)
 */
@Composable
fun ScorersScreen(viewModel: FavouritesViewModel = hiltViewModel()) {

    val selectedTab = viewModel.selectedTab.value
    val screenState = viewModel.screenState.value

    Column(modifier = Modifier.fillMaxSize()) {
        // === Верхняя половина экрана (табы + список избранного) ===
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.5f)
        ) {
            // TabRow с тремя табами
            FavouriteTabs(
                selectedTab = selectedTab,
                onTabSelected = { tab ->
                    viewModel.onTabSelected(tab)
                }
            )

            // Динамический контент в зависимости от selectedTab
            when (selectedTab) {
//                FavouriteTab.TOURNAMENTS -> {
//                    if (screenState.favouriteTournaments.isEmpty()) {
//                        EmptyFavouritesPlaceholder("Нет избранных турниров")
//                    } else {
//                        LazyColumn(modifier = Modifier.fillMaxSize()) {
//                            items(screenState.favouriteTournaments) { tournament ->
//                                TournamentListItem(tournament = tournament)
//                            }
//                        }
//                    }
//                }
                FavouriteTab.TEAMS -> {
                    if (screenState.favouriteTeams.isEmpty()) {
                        EmptyFavouritesPlaceholder("Нет избранных команд")
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            items(screenState.favouriteTeams) { team ->
                                TeamListItem(team = team)
                            }
                        }
                    }
                }
                FavouriteTab.PLAYERS -> {
                    if (screenState.favouritePlayers.isEmpty()) {
                        EmptyFavouritesPlaceholder("Нет избранных игроков")
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            items(screenState.favouritePlayers) { player ->
                                PlayerListItem(player = player)
                            }
                        }
                    }
                }
            }
        }

        // === Нижняя половина экрана (Events) ===
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.5f)
        ) {
            // Заголовок Events
            Text(
                text = "Events",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp)
            )

            // Список матчей с loading/error состояниями
            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    screenState.isMatchesLoading -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center),
                            color = colorResource(id = R.color.purple)
                        )
                    }
                    screenState.matchesError.isNotBlank() -> {
                        Text(
                            text = screenState.matchesError,
                            color = MaterialTheme.colors.error,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                                .align(Alignment.Center)
                        )
                    }
                    screenState.favouriteMatches.isEmpty() -> {
                        Text(
                            text = "Нет матчей с избранными элементами",
                            fontSize = 14.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                                .align(Alignment.Center)
                        )
                    }
                    else -> {
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            items(screenState.favouriteMatches) { match ->
                                MatchEventItem(match = match)
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Компонент TabRow с тремя табами: Tournaments, Players, Teams
 */
@Composable
fun FavouriteTabs(
    selectedTab: FavouriteTab,
    onTabSelected: (FavouriteTab) -> Unit
) {
    val tabs = listOf(
//        FavouriteTab.TOURNAMENTS to "Tournaments",
        FavouriteTab.PLAYERS to "Players",
        FavouriteTab.TEAMS to "Teams"
    )

    val selectedIndex = tabs.indexOfFirst { it.first == selectedTab }

    TabRow(
        selectedTabIndex = selectedIndex,
        backgroundColor = colorResource(id = R.color.purple),
        contentColor = Color.White
    ) {
        tabs.forEach { (tab, title) ->
            Tab(
                text = {
                    Text(
                        text = title,
                        color = if (selectedTab == tab) Color.White else Color.LightGray,
                        fontSize = 14.sp
                    )
                },
                selected = selectedTab == tab,
                onClick = {
                    onTabSelected(tab)
                }
            )
        }
    }
}

/**
 * Placeholder для пустых списков избранного
 */
@Composable
fun EmptyFavouritesPlaceholder(message: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            fontSize = 14.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
    }
}
