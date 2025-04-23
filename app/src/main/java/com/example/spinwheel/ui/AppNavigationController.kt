package com.example.spinwheel.ui

import android.os.Debug
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavController
import com.example.home.model.Game
import com.example.home.model.GameType
import com.example.home.navigation.DefaultHomeNavigation
import com.example.home.navigation.HomeNavigation
import com.example.roulette.navigation.DefaultRouletteNavigation
import com.example.roulette.navigation.RouletteNavigation

@Composable
fun rememberAppNavigationController(navController: NavController): AppNavigationController {
    return remember(navController) { AppNavigationController(navController) }
}

class AppNavigationController(
    private val navController: NavController
):
    HomeNavigation by DefaultHomeNavigation(navController),
    RouletteNavigation by DefaultRouletteNavigation(navController) {
    fun navigateBack() {
        if (navController.previousBackStackEntry == null) {
            return
        }
        try {
            navController.navigateUp()
        } catch (ex: Exception) {
            Log.d("navigation", "backStack empty")
        }
    }

    fun navigateToGame(game: GameType) {
        when(game.gameType) {
            Game.Roulette -> navigationToListRoulette()
            Game.ChooseNumber -> {}
            Game.Ranking -> {}
            Game.Homograft -> {}
        }
    }
}