package com.example.touch.screen.result

import android.content.Context
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ui.utils.ScreenshotStore
import com.example.utils.saveBitmapToAppExternal
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ResultScreenViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val screenshotStore: ScreenshotStore
) : ViewModel() {
    private val _uiState = MutableStateFlow(UiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            screenshotStore.captureImage.collectLatest { image ->
                _uiState.update { it.copy(image = image) }
            }
        }

        viewModelScope.launch {
            uiState.collectLatest { it ->
                it.image?.let { image ->
                    val bitmap = image.asAndroidBitmap()
                    context.saveBitmapToAppExternal(bitmap)
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        screenshotStore.reset()
    }

    data class UiState(
        val image: ImageBitmap? = null,
        val uri: Uri? = null
    )
}