package com.example.touch.screen.procces

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.designsystem.component.SWSelectQuantityDropDown
import com.example.designsystem.component.cartoonCard
import com.example.touch.screen.procces.component.instruction
import com.example.touch.screen.procces.component.title
import com.example.ui.component.CongratulationAnimation
import com.example.ui.component.DrawPointingPosition
import com.example.ui.component.FingerTouchPoint
import com.example.ui.component.NavigationBackButtonWithNoEffect
import com.example.ui.component.NavigationTopBarTitle
import com.example.ui.component.multipleTouchHandle
import com.example.ui.component.rememberFingerTouchState
import com.example.ui.model.Game
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun TouchProcessScreen(
    navigateBack: () -> Unit,
    navigateToResult: (gameType: Game, param: Any?) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TouchProcessViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    LaunchedEffect(uiState.error) {
        if (uiState.error.isNotEmpty()) {
            Toast.makeText(context, uiState.error, Toast.LENGTH_SHORT).show()
            viewModel.resetErrorMessage()
        }
    }

    TouchProcessContent(
        uiState = uiState,
        onResultUI = { viewModel.ResultUI(it) },
        changeQuantity = viewModel::setQuantity,
        onProcessTouch = viewModel::process,
        selectedColor = viewModel::selectColor,
        onFingerUp = viewModel::onFingerUp,
        saveScreenshot = viewModel::saveScreenshot,
        navigateBack = navigateBack,
        navigateToResult = navigateToResult,
        playResultSound = viewModel::playMusic,
        modifier = modifier
    )
}

@Composable
fun TouchProcessContent(
    uiState: TouchProcessViewModel.UiState,
    onResultUI: @Composable (modifier: Modifier) -> Unit,
    onProcessTouch: (List<FingerTouchPoint>) -> Unit,
    selectedColor: () -> Color,
    onFingerUp: (color: Color) -> Unit,
    changeQuantity: (quantity: Int) -> Unit,
    saveScreenshot: (image: ImageBitmap) -> Unit,
    navigateBack: () -> Unit,
    navigateToResult: (gameType: Game, param: Any?) -> Unit,
    playResultSound: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()

    ) {
        NavigationTopBarTitle(
            navigationButton = {
                NavigationBackButtonWithNoEffect(navigateBack)
            },
            titleContent = {
                Text(text = title(uiState.gameType))
            },

            actionButton = {
                if (uiState.gameType != Game.Ranking) {
                    SWSelectQuantityDropDown(
                        quantity = uiState.quantity,
                        onSelected = changeQuantity
                    )
                }
            },
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            instruction(uiState.gameType),
            style = MaterialTheme.typography.bodyMedium,
            minLines = 2,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        )


        val fingerTouchState = rememberFingerTouchState()
        val scope = rememberCoroutineScope()
        val graphicsLayer = rememberGraphicsLayer()
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp, end = 16.dp, bottom = 16.dp)
                .cartoonCard(
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.extraLarge,
                )
                .multipleTouchHandle(
                    enable = !uiState.processDone,
                    fingerTouchState = fingerTouchState,
                    colorSelected = selectedColor,
                    onFingerUp = onFingerUp
                )
                .drawWithContent {

                    // call record to capture the content in the graphics layer
                    graphicsLayer.record {
                        // draw the contents of the composable into the graphics layer
                        this@drawWithContent.drawContent()
                    }
                    // draw the graphics layer on the visible canvas
                    drawLayer(graphicsLayer)


                }
        ) {
            DrawPointingPosition(
                fingerTouchState = fingerTouchState,
                modifier = Modifier.fillMaxSize()
            )

            if (uiState.processDone) {
                onResultUI(Modifier.fillMaxSize())
                CongratulationAnimation(isPlay = true, modifier = Modifier.fillMaxSize())
            }
        }

        LaunchedEffect(uiState.processDone) {
            if (uiState.processDone) {
                playResultSound()
                delay(1500L)
                scope.launch(Dispatchers.Default) {
                    val imgBitmap = graphicsLayer.toImageBitmap()
                    withContext(Dispatchers.Main) {
                        saveScreenshot(imgBitmap)
                        //navigate to result screen
                        navigateToResult(uiState.gameType, uiState.quantity)
                    }

                }
            }
        }

        DisposableEffect(fingerTouchState.size()) {
            val job = if (fingerTouchState.size() > 0) scope.launch {
                delay(3000L)
                onProcessTouch(fingerTouchState.snapshot())
            } else null

            onDispose {
                job?.cancel()
            }
        }
    }
}
