package com.example.touch.screen.procces

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.navigation.toRoute
import com.example.designsystem.theme.pickerColor
import com.example.touch.navigation.TouchRoute
import com.example.ui.component.FingerTouchPoint
import com.example.ui.model.ChooseNumber
import com.example.ui.model.FingerPointHandler
import com.example.ui.model.Game
import com.example.ui.model.HomoGraft
import com.example.ui.model.Ranking
import com.example.ui.utils.ScreenshotStore
import com.example.utils.AudioPlayer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class TouchProcessViewModel @Inject constructor(
    private val screenshotStore: ScreenshotStore,
    private val audioPlayer: AudioPlayer,
    saveStateHandle: SavedStateHandle
) : ViewModel() {
    private val gameType = saveStateHandle.toRoute<TouchRoute.Process>().gameType
    private var touchHandle: FingerPointHandler<*>

    private val _uiState = MutableStateFlow(UiState())
    val uiState = _uiState.asStateFlow()

    init {
        _uiState.update { it.copy(gameType = gameType) }
        touchHandle = when (gameType) {
            Game.Ranking -> {
                Ranking()
            }

            Game.ChooseNumber -> {
                ChooseNumber()
            }

            Game.Homograft -> {
                HomoGraft()
            }

            else -> throw UnsupportedOperationException("This game type not supported")
        }

    }

    fun process(finger: List<FingerTouchPoint>) {
        try {
            touchHandle.action(finger, _uiState.value.quantity)
            _uiState.update { it.copy(processDone = true) }
        } catch (e: Exception) {
            _uiState.update { it.copy(error = e.message ?: "") }
        }
    }

    fun onFingerUp(color: Color) {
        touchHandle.onFingerUp(color)
    }

    fun selectColor(): Color = try {
        touchHandle.randomnize()
    } catch (e: Exception) {
        _uiState.update { it.copy(error = e.message ?: "") }
        pickerColor.random()
    }

    @Composable
    fun ResultUI(modifier: Modifier = Modifier) {
        touchHandle.DrawUI(modifier)
    }

    fun resetErrorMessage() {
        _uiState.update { it.copy(error = "") }
    }

    fun setQuantity(quantity: Int) {
        _uiState.update { it.copy(quantity = quantity) }
    }

    fun saveScreenshot(imageBitmap: ImageBitmap) {
        screenshotStore.captureImage(imageBitmap)
    }

    fun playMusic() {
        audioPlayer.playTouchGameResultAudio()
    }

    data class UiState(
        val gameType: Game = Game.Ranking,
        val quantity: Int = 1,
        val processDone: Boolean = false,
        val error: String = ""
    )
}