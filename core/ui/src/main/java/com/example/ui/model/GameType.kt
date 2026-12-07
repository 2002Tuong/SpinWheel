package com.example.ui.model

import kotlinx.serialization.Serializable

data class GameType(
    val gameType: Game,
    val thumb: Int,
    val title: Int,
    val description: Int,
    val onClick: () -> Unit
)

@Serializable
enum class Game {
    Roulette, ChooseNumber, Ranking, Homograft,
    // Party games (feature:party), not touch-based
    TruthOrDare, TeamSplit, DiceCoin,
}


