package com.example.livescore.presentation.navigation

import com.example.livescore.R

sealed class BottomNavItem(var title: String, var icon: Int, var screen_route: String) {
    object General : BottomNavItem("General", R.drawable.ic_games, "general")
    object Standings : BottomNavItem("Standings", R.drawable.ic_league, "standings")
    object Topscorer : BottomNavItem("TopScorers", R.drawable.ic_scorers, "TopScorers")
}
