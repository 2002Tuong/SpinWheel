package com.example.home.screen.home


import com.example.designsystem.component.centeredMaxWidth
import com.example.designsystem.component.AdaptiveDefaults
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.designsystem.component.SWIconButton
import com.example.designsystem.theme.cartoonCardColors
import com.example.home.R
import com.example.home.component.HomeScreenItem
import com.example.ui.component.NavigationTopBar
import com.example.ui.model.Game
import com.example.ui.model.GameType

@Composable
fun HomeScreen(
    onNavigateToGame: (GameType) -> Unit,
    onNavigateToSetting: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeScreenViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.playAudioIfNeed()
    }

    HomeScreenContent(
        uiState,
        onNavigateToGame = {
            onNavigateToGame(it)
        },
        onNavigateToSetting = onNavigateToSetting,
        onDisableAudio = viewModel::disableAudio,
        onEnableAudio = viewModel::enableAudio,
        modifier = modifier.padding(horizontal = 13.dp)
    )
}

@Composable
private fun HomeScreenContent(
    uiState: HomeScreenViewModel.UiState,
    onNavigateToGame: (GameType) -> Unit,
    onNavigateToSetting: () -> Unit,
    onDisableAudio: () -> Unit,
    onEnableAudio: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyVerticalGrid(
        // 2 columns on phones, 3-6 on landscape / foldables / tablets.
        columns = GridCells.Adaptive(minSize = 165.dp),
        modifier = modifier
            .fillMaxSize()
            .centeredMaxWidth(AdaptiveDefaults.GridMaxWidth),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp, start = 4.dp, end = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }, key = "header") {
            Column {
                NavigationTopBar(
                    titleContent = {
                        Text(
                            stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineSmall
                        )
                    },
                    actionButton = {
                        Row {
                            ActionButton(
                                onClick = {
                                    if (uiState.shouldPlayAudio) onDisableAudio() else onEnableAudio()
                                }
                            ) {
                                Icon(
                                    painter = painterResource(
                                        if (uiState.shouldPlayAudio) com.example.designsystem.R.drawable.volume_up
                                        else com.example.designsystem.R.drawable.volume_off
                                    ),
                                    contentDescription = stringResource(R.string.music_toggle),
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            ActionButton(onClick = onNavigateToSetting) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_setting),
                                    contentDescription = stringResource(R.string.setting),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                )
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    stringResource(R.string.home_headline),
                    style = MaterialTheme.typography.headlineLarge,
                )
                Text(
                    stringResource(R.string.home_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                )
            }
        }

        itemsIndexed(LIST_FEATURE, key = { _, item -> item.gameType.name }) { index, game ->
            HomeScreenItem(
                gameType = game,
                color = cartoonCardColors[index % cartoonCardColors.size],
                navigateToGame = onNavigateToGame,
            )
        }
    }
}

@Composable
fun ActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    SWIconButton(
        onClick = onClick,
        modifier = modifier,
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        content = content
    )
}

val LIST_FEATURE = listOf(
    GameType(
        gameType = Game.Roulette,
        thumb = R.drawable.roulettee,
        title = R.string.roulette,
        description = R.string.roulette_description,
        onClick = {}
    ),
    GameType(
        gameType = Game.ChooseNumber,
        thumb = R.drawable.number,
        title = R.string.choose_number,
        description = R.string.choose_number_description,
        onClick = {}
    ),
    GameType(
        gameType = Game.Ranking,
        thumb = R.drawable.ranking,
        title = R.string.ranking,
        description = R.string.ranking_description,
        onClick = {}
    ),
    GameType(
        gameType = Game.Homograft,
        thumb = R.drawable.hifive,
        title = R.string.homograft,
        description = R.string.homograft_description,
        onClick = {}),
    GameType(
        gameType = Game.TruthOrDare,
        thumb = R.drawable.thumb_truth_or_dare,
        title = R.string.truth_or_dare,
        description = R.string.truth_or_dare_description,
        onClick = {}),
    GameType(
        gameType = Game.TeamSplit,
        thumb = R.drawable.thumb_team_split,
        title = R.string.team_split,
        description = R.string.team_split_description,
        onClick = {}),
    GameType(
        gameType = Game.DiceCoin,
        thumb = R.drawable.thumb_dice_coin,
        title = R.string.dice_and_coin,
        description = R.string.dice_and_coin_description,
        onClick = {}),
)

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    HomeScreen(
        onNavigateToGame = {},
        onNavigateToSetting = {})
}