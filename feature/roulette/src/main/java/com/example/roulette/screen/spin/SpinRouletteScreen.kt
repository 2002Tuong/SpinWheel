package com.example.roulette.screen.spin

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.designsystem.component.SWAlertDialog
import com.example.designsystem.component.SWButton
import com.example.designsystem.component.SWConfirmDialog
import com.example.designsystem.theme.SpinWheelTheme
import com.example.roulette.R
import com.example.ui.component.CongratulationAnimation
import com.example.ui.component.NavigationBackButtonWithNoEffect
import com.example.ui.component.NavigationTopBarTitle
import com.example.ui.component.AdaptiveWheelLayout
import com.example.ui.component.SpinWheel
import com.example.ui.component.pieceCount
import com.example.ui.component.rememberSpinWheelState
import kotlinx.coroutines.launch

@Composable
fun SpinRouletteScreen(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SpinRouletteViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SpinRouletteContent(
        uiState = uiState,
        navigateBack = navigateBack,
        onSpinStart = viewModel::onSpinStart,
        onSpinEnd = viewModel::onSpinEnd,
        onCloseResultDialog = viewModel::closeDialogResult,
        onRemoveOption = viewModel::removeOption,
        modifier = modifier
    )
}

@Composable
private fun SpinRouletteContent(
    navigateBack: () -> Unit,
    onSpinStart: () -> Unit,
    onSpinEnd: (Int) -> Unit,
    onCloseResultDialog: () -> Unit,
    onRemoveOption: () -> Unit,
    uiState: SpinRouletteViewModel.UiState,
    modifier: Modifier = Modifier
) {
    Box {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            NavigationTopBarTitle(
                navigationButton = { NavigationBackButtonWithNoEffect(onClick = navigateBack) }
            ) {
                Text(stringResource(R.string.roulette))
            }
            uiState.roulette?.let {
                // Must be the number of pieces, not options: an option with quantity 3
                // occupies 3 pieces. Using options.size made the result land on the wrong piece.
                val spinState = rememberSpinWheelState(
                    it.pieceCount(),
                    onFinished = onSpinEnd
                )
                val scope = rememberCoroutineScope()

                AdaptiveWheelLayout(
                    modifier = Modifier.weight(1f),
                    header = {
                        Text(
                            it.name,
                            style = MaterialTheme.typography.titleLarge,
                            textAlign = TextAlign.Center,
                        )
                    },
                    wheel = { wheelModifier ->
                        SpinWheel(spinState, roulette = it, modifier = wheelModifier)
                    },
                    controls = {
                        SWButton(
                            onClick = {
                                if (spinState.isSpinning) return@SWButton
                                scope.launch {
                                    onSpinStart()
                                    spinState.spin()
                                }
                            },
                            shape = CircleShape,
                            modifier = Modifier
                                .fillMaxWidth(0.7f)
                                .widthIn(max = 360.dp)
                                .padding(bottom = 16.dp)
                                .height(64.dp)
                        ) {
                            Text(
                                stringResource(R.string.spin).uppercase() + "!",
                                style = MaterialTheme.typography.headlineSmall
                            )
                        }
                    },
                )

                if (uiState.showResult) {
                    if (uiState.roulette.options.size > 2) {
                        SWConfirmDialog(
                            onDismissRequest = onCloseResultDialog,
                            onOkClick = {
                                onRemoveOption()
                                onCloseResultDialog()
                            },
                            onCancelClick = onCloseResultDialog,
                            messageContent = {
                                Text(
                                    stringResource(R.string.we_have_a_winner),
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    uiState.result!!.option,
                                    style = MaterialTheme.typography.titleLarge
                                )

                            },
                            confirmText = { Text(stringResource(R.string.remove, "")) },
                            cancelText = { Text(stringResource(R.string.close)) },
                        )
                    } else {
                        SWAlertDialog(
                            onDismissRequest = onCloseResultDialog,
                            onOkClick = onCloseResultDialog,
                            messageContent = {
                                Text(
                                    stringResource(R.string.we_have_a_winner),
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    uiState.result!!.option,
                                    style = MaterialTheme.typography.titleLarge
                                )

                            },
                            confirmText = { Text(stringResource(R.string.close)) },
                        )
                    }
                }
            }
        }
        if (uiState.playingResultAnimation) {
            CongratulationAnimation(
                isPlay = uiState.playingResultAnimation,
                modifier = Modifier.fillMaxSize()
            )
        }
    }


}

@Preview
@Composable
private fun SpinRouletteContentPreview() {
    SpinWheelTheme {
        SpinRouletteContent(
            uiState = SpinRouletteViewModel.UiState(),
            navigateBack = {},
            onSpinStart = {},
            onSpinEnd = {},
            onCloseResultDialog = {  },
            onRemoveOption = {},
        )
    }
}