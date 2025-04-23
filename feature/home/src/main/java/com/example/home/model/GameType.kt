package com.example.home.model

data class GameType(
    val gameType: Game,
    val thumb: Int,
    val title: Int,
    val description: Int,
    val onClick: () -> Unit
)

sealed class Game() {
    data object Roulette: Game()
    data object ChooseNumber: Game()
    data object Ranking: Game()
    data object Homograft: Game()
}
