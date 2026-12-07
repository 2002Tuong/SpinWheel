package com.example.spinwheel.ui

import com.example.party.navigation.partyGraph
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.home.navigation.HomeRoute
import com.example.home.screen.home.HomeScreen
import com.example.home.screen.music.MusicScreen
import com.example.home.screen.setting.SettingScreen
import com.example.roulette.navigation.RouletteRoute
import com.example.roulette.screen.dashboard.ListRouletteScreen
import com.example.roulette.screen.edit.EditRouletteScreen
import com.example.roulette.screen.preview.PreviewScreen
import com.example.roulette.screen.spin.SpinRouletteScreen
import com.example.spinwheel.ui.splash.SplashScreen
import com.example.touch.navigation.TouchRoute
import com.example.touch.screen.dare.DareScreenScreen
import com.example.touch.screen.procces.TouchProcessScreen
import com.example.touch.screen.result.ResultScreenScreen

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier
) {

    val navController = rememberNavController()
    val appNavigation = rememberAppNavigationController(navController)
    NavHost(
        navController = navController,
        startDestination = GlobalRoute.Splash,
        modifier = modifier
    ) {
        composable<GlobalRoute.Splash> {
            SplashScreen(
                navigateToHomeScreen = appNavigation::navigationToHome
            )
        }

        composable<HomeRoute.Home> {
            HomeScreen(
                onNavigateToGame = appNavigation::navigateToGame,
                onNavigateToSetting = appNavigation::navigateToSetting
            )
        }

        composable<RouletteRoute.List> {
            ListRouletteScreen(
                navigateToAddRoulette = appNavigation::navigationToAddRoulette,
                navigateToSpinRoulette = appNavigation::navigationToSpinRoulette,
                navigateBack = appNavigation::navigateBack,
                navigateToEditRoulette = appNavigation::navigationToEditRoulette
            )
        }

        composable<RouletteRoute.Edit> {
            EditRouletteScreen(
                navigateBack = appNavigation::navigateBack,
                navigateToPreview = appNavigation::navigationToPreviewRoulette,
                navigateToSpin = appNavigation::navigationToSpinRoulette
            )
        }

        composable<RouletteRoute.Preview> {
            PreviewScreen(
                navigateBack = appNavigation::navigateBack,
                navigateToSpin = appNavigation::navigationToSpinRoulette
            )
        }

        composable<RouletteRoute.Spin> {
            SpinRouletteScreen(
                navigateBack = appNavigation::navigateBack
            )
        }

        composable<TouchRoute.Process> {
            TouchProcessScreen(
                navigateBack = appNavigation::navigateBack,
                navigateToResult = appNavigation::navigateToResult,
            )
        }

        composable<TouchRoute.Result> {
            ResultScreenScreen(
                navigateBack = appNavigation::navigateBack,
                navigateToHome = appNavigation::navigateBack,
                tryAgain = appNavigation::navigateBack
            )
        }

        composable<TouchRoute.Dare> {
            DareScreenScreen(
                navigateBack = appNavigation::navigateBack
            )
        }

        composable<HomeRoute.Setting> {
            SettingScreen(
                onBackClick = appNavigation::navigateBack,
                onNavigateToMusic = appNavigation::navigateToMusic,
                onNavigateToLanguage = {}
            )
        }

        composable<HomeRoute.Music> {
            MusicScreen(
                onBackClick = appNavigation::navigateBack
            )
        }

        partyGraph(navigateBack = appNavigation::navigateBack)
    }
}