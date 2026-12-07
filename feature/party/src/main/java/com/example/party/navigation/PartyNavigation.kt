package com.example.party.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.party.screen.DiceCoinScreen
import com.example.party.screen.TeamSplitScreen
import com.example.party.screen.TruthOrDareScreen
import kotlinx.serialization.Serializable

object PartyRoute {
    @Serializable
    data object TruthOrDare

    @Serializable
    data object TeamSplit

    @Serializable
    data object DiceCoin
}

interface PartyNavigation {
    fun navigateToTruthOrDare()
    fun navigateToTeamSplit()
    fun navigateToDiceCoin()
}

class DefaultPartyNavigation(private val navController: NavController) : PartyNavigation {
    override fun navigateToTruthOrDare() {
        navController.navigate(PartyRoute.TruthOrDare)
    }

    override fun navigateToTeamSplit() {
        navController.navigate(PartyRoute.TeamSplit)
    }

    override fun navigateToDiceCoin() {
        navController.navigate(PartyRoute.DiceCoin)
    }
}

/** Registers every party game screen. Call from the app's NavHost. */
fun NavGraphBuilder.partyGraph(navigateBack: () -> Unit) {
    composable<PartyRoute.TruthOrDare> { TruthOrDareScreen(navigateBack = navigateBack) }
    composable<PartyRoute.TeamSplit> { TeamSplitScreen(navigateBack = navigateBack) }
    composable<PartyRoute.DiceCoin> { DiceCoinScreen(navigateBack = navigateBack) }
}
