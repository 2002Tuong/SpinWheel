package com.example.touch.screen.result

import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ui.utils.ScreenshotStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ResultScreenViewModel @Inject constructor(
    private val screenshotStore: ScreenshotStore
) : ViewModel() {
    private val _uiState = MutableStateFlow(UiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            screenshotStore.captureImage.collect { image ->
                _uiState.update { it.copy(image = image) }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        screenshotStore.reset()
    }

    data class UiState(
        val image: ImageBitmap? = null
    )
}