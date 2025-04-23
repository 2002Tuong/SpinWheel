package com.example.spinwheel.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.home.navigation.HomeRoute
import com.example.home.screen.HomeScreen
import com.example.roulette.navigation.RouletteRoute
import com.example.roulette.screen.dashboard.ListRouletteScreen
import com.example.roulette.screen.edit.EditRouletteScreen
import com.example.roulette.screen.preview.PreviewScreen
import com.example.roulette.screen.spin.SpinRouletteScreen
import com.example.spinwheel.ui.splash.SplashScreen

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
                onNavigateToGame = appNavigation::navigateToGame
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
    }
}