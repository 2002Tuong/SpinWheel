package com.example.touch.screen.procces.component


import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.touch.R
import com.example.ui.model.Game


@Composable
internal fun title(
    gameType: Game,
): String = when (gameType) {
    Game.Roulette -> ""
    Game.ChooseNumber -> stringResource(R.string.choose_number)
    Game.Ranking -> stringResource(R.string.ranking)
    Game.Homograft -> stringResource(R.string.homograft)
    // Not touch games: never shown on this screen
    Game.TruthOrDare, Game.TeamSplit, Game.DiceCoin -> ""
}


@Composable
internal fun instruction(
    gameType: Game
): String = when (gameType) {
    Game.Roulette -> ""
    Game.ChooseNumber -> stringResource(R.string.instruction_choose_number)
    Game.Ranking -> stringResource(R.string.instruction_ranking)
    Game.Homograft -> stringResource(R.string.instruction_homo_graft)
    Game.TruthOrDare, Game.TeamSplit, Game.DiceCoin -> ""
}