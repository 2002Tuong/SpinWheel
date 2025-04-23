package com.example.roulette.navigation

import com.example.model.Roulette
import kotlinx.serialization.Serializable

sealed class RouletteRoute {
    @Serializable
    data object List
    @Serializable
    data class Edit(val id: Int?)
    @Serializable
    data object Preview
    @Serializable
    data class Spin(val id: Int)
}