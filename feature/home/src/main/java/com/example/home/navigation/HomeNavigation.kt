package com.example.home.navigation

import androidx.navigation.NavController
import androidx.navigation.NavOptions
import androidx.navigation.NavOptionsBuilder
import com.example.ui.utils.popToRoot

interface HomeNavigation {
    fun navigationToHome()
}

class DefaultHomeNavigation(
    private val navController: NavController
) : HomeNavigation {
    override fun navigationToHome() {
        navController.navigate(HomeRoute.Home) {
            popToRoot()
        }
    }
}