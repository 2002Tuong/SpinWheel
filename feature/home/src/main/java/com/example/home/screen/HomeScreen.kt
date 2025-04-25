package com.example.home.screen


import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.designsystem.component.SWIconButton
import com.example.designsystem.theme.black
import com.example.designsystem.theme.neutral_300
import com.example.designsystem.theme.neutral_500
import com.example.home.R
import com.example.home.component.HomeScreenItem
import com.example.home.model.Game
import com.example.home.model.GameType
import com.example.ui.component.NavigationTopBar
import android.util.Log
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.LifecycleStartStopEffectScope
import androidx.lifecycle.compose.LocalLifecycleOwner

@Composable
fun HomeScreen(
    onNavigateToGame: (GameType) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeScreenViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LifecycleStartEffect(uiState.shouldPlayAudio, uiState.audioName) {
        if(uiState.shouldPlayAudio) {
            viewModel.playAudio()
        } else {
            viewModel.stopAudio()
        }

        onStopOrDispose {
            viewModel.stopAudio()
        }
    }

    HomeScreenContent(
        uiState,
        onNavigateToGame = {
            onNavigateToGame(it)
            if(it.gameType == Game.Roulette) {
                viewModel.stopAudio()
            }
        },
        onDisableAudio = viewModel::disableAudio,
        onEnableAudio = viewModel::enableAudio,
        modifier = modifier.padding(horizontal = 13.dp)
    )
}

@Composable
private fun HomeScreenContent(
    uiState: HomeScreenViewModel.UiState,
    onNavigateToGame: (GameType) -> Unit,
    onDisableAudio: () -> Unit,
    onEnableAudio: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .verticalScroll(state = rememberScrollState())
            .fillMaxSize(),
    ) {
        NavigationTopBar(
            titleContent = {
                Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineSmall)
            },
            actionButton = {
                Row {
                    ActionButton(
                        onClick = {
                            if(uiState.shouldPlayAudio) {
                                onDisableAudio()
                            } else {
                                onEnableAudio()
                            }
                        }
                    ) {
                        if(uiState.shouldPlayAudio) {
                            Icon(
                                painter = painterResource(com.example.designsystem.R.drawable.volume_up),
                                contentDescription = "",
                                modifier = Modifier.size(32.dp))
                        } else {
                            Icon(
                                painter = painterResource(com.example.designsystem.R.drawable.volume_off),
                                contentDescription = "",
                                modifier = Modifier.size(32.dp))
                        }

                    }

                    Spacer(modifier = Modifier.width(20.dp))

                    ActionButton(
                        onClick = {}
                    ) {
                        Icon(
                            painter = painterResource(com.example.designsystem.R.drawable.volume_up),
                            contentDescription = "",
                            modifier = Modifier.size(32.dp))
                    }
                }
            }
        )

        Spacer(modifier = Modifier.height(50.dp))

        LIST_FEATURE.forEach {
            HomeScreenItem(
                gameType = it,
                navigateToGame = onNavigateToGame
            )
            Spacer(modifier = Modifier.height(30.dp))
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
            containerColor = neutral_300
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
        onClick = {})
)

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    HomeScreen(onNavigateToGame = {})
}