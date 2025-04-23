package com.example.spinwheel.ui

import kotlinx.serialization.Serializable

sealed class GlobalRoute {
    @Serializable
    object Splash : GlobalRoute()
}