package com.example.home.navigation

import androidx.navigation.NavController
import com.example.ui.utils.popToRoot

interface HomeNavigation {
    fun navigationToHome()
    fun navigateToSetting()
    fun navigateToMusic()
}

class DefaultHomeNavigation(
    private val navController: NavController
) : HomeNavigation {
    override fun navigationToHome() {
        navController.navigate(HomeRoute.Home) {
            popToRoot()
        }
    }

    override fun navigateToSetting() {
        navController.navigate(HomeRoute.Setting)
    }

    override fun navigateToMusic() {
        navController.navigate(HomeRoute.Music)
    }
}