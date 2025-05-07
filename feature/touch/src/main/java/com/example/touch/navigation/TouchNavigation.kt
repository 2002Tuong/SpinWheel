package com.example.touch.navigation

import androidx.navigation.NavController
import com.example.ui.model.Game

interface TouchNavigation {
    fun navigateToTouchProcess(gameType: Game)
    fun navigateToResult()
    fun navigateToDare(quantity: Int)
}


class DefaultTouchNavigation(private val navController: NavController) : TouchNavigation {
    override fun navigateToTouchProcess(gameType: Game) {
        navController.navigate(TouchRoute.Process(gameType))
    }

    override fun navigateToResult() {
        navController.navigate(TouchRoute.Result) {
            popUpTo<TouchRoute.Process> {
                inclusive = true
            }
        }
    }

    override fun navigateToDare(quantity: Int) {
        navController.navigate(TouchRoute.Dare(quantity)) {
            popUpTo<TouchRoute.Process> {
                inclusive = true
            }
        }
    }

}