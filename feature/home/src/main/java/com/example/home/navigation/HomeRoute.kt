package com.example.home.navigation

import kotlinx.serialization.Serializable

sealed class HomeRoute {
    @Serializable
    data object Home: HomeRoute()
}