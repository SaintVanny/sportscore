package com.example.livescore.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.livescore.presentation.Screen
import com.example.livescore.presentation.screens.matchdetails.MatchDetailsScreen
import com.example.livescore.presentation.screens.general.MatchesScreen
import com.example.livescore.presentation.screens.favourites.components.ScorersScreen

/**
 * Граф навигации приложения
 *
 * Определяет все маршруты навигации и связывает их с composable экранами
 */
@Composable
fun NavigationGraph(navController: NavHostController) {
    NavHost(navController, startDestination = BottomNavItem.General.screen_route) {
        composable(BottomNavItem.General.screen_route) {
            MatchesScreen(navController = navController)
        }
        composable(BottomNavItem.Favourites.screen_route) {
            ScorersScreen()
        }
        /**
         * Маршрут для экрана детальной информации о матче
         *
         * Параметры:
         * - id: ID матча
         * - sportType: Тип спорта (SOCCER, BASKETBALL, HOCKEY, BASEBALL, VOLLEYBALL)
         *
         * Формат: "match_details_screen/{id}/{sportType}"
         */
        composable(
            route = Screen.MatchDetailsScreen.route + "/{${Screen.MatchDetailsScreen.PARAM_MATCH_ID}}/{${Screen.MatchDetailsScreen.PARAM_SPORT_TYPE}}"
        ) {
            MatchDetailsScreen()
        }
    }
}
