package com.example.livescore.presentation.navigation

import com.example.livescore.R

sealed class BottomNavItem(var title: String, var icon: Int, var screen_route: String) {
    object General : BottomNavItem("General", R.drawable.ic_games, "general")
    object Match : BottomNavItem("Match", R.drawable.ic_league, "match")
    object Favourites : BottomNavItem("Favourites", R.drawable.ic_scorers, "favourites")
}
