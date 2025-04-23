package com.example.roulette.navigation

import androidx.navigation.NavController
import androidx.navigation.navOptions
import com.example.model.Roulette

interface RouletteNavigation {
    fun navigationToListRoulette()
    fun navigationToEditRoulette(id: Int?)
    fun navigationToAddRoulette()
    fun navigationToPreviewRoulette()
    fun navigationToSpinRoulette(id: Int)
}

class DefaultRouletteNavigation(
    private val navController: NavController
) : RouletteNavigation {
    override fun navigationToListRoulette() {
        navController.navigate(RouletteRoute.List)
    }

    override fun navigationToEditRoulette(id: Int?) {
        navController.navigate(RouletteRoute.Edit(id))
    }

    override fun navigationToAddRoulette() {
        navController.navigate(RouletteRoute.Edit(null))
    }

    override fun navigationToPreviewRoulette() {
        navController.navigate(RouletteRoute.Preview)
    }

    override fun navigationToSpinRoulette(id: Int) {
        navController.navigate(RouletteRoute.Spin(id), navOptions {
            popUpTo(RouletteRoute.List)
        })
    }

}