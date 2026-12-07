package com.example.spinwheel.ui

import com.example.party.navigation.DefaultPartyNavigation
import com.example.party.navigation.PartyNavigation
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavController
import com.example.home.navigation.DefaultHomeNavigation
import com.example.home.navigation.HomeNavigation
import com.example.roulette.navigation.DefaultRouletteNavigation
import com.example.roulette.navigation.RouletteNavigation
import com.example.touch.navigation.DefaultTouchNavigation
import com.example.touch.navigation.TouchNavigation
import com.example.ui.model.Game
import com.example.ui.model.GameType

@Composable
fun rememberAppNavigationController(navController: NavController): AppNavigationController {
    return remember(navController) { AppNavigationController(navController) }
}

class AppNavigationController(
    private val navController: NavController
):
    HomeNavigation by DefaultHomeNavigation(navController),
    RouletteNavigation by DefaultRouletteNavigation(navController),
    TouchNavigation by DefaultTouchNavigation(navController),
    PartyNavigation by DefaultPartyNavigation(navController) {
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
            Game.TruthOrDare -> navigateToTruthOrDare()
            Game.TeamSplit -> navigateToTeamSplit()
            Game.DiceCoin -> navigateToDiceCoin()
            else -> navigateToTouchProcess(game.gameType)
        }
    }

    fun navigateToResult(game: Game, params: Any? = null) {
        when (game) {
            Game.Roulette -> throw Exception("Not supported this game")
            Game.ChooseNumber -> {
                navigateToDare(params as Int)
            }

            else -> navigateToResult()
        }
    }
}