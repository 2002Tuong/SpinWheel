package com.example.touch.navigation

import com.example.ui.model.Game
import kotlinx.serialization.Serializable

object TouchRoute {
    @Serializable
    data class Process(val gameType: Game)

    @Serializable
    data object Result

    @Serializable
    data class Dare(val quantity: Int)
}