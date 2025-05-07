package com.example.ui.utils

import androidx.compose.ui.graphics.ImageBitmap
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class ScreenshotStore {
    val _captureImage = MutableStateFlow<ImageBitmap?>(null)
    val captureImage = _captureImage.asStateFlow()


    fun captureImage(image: ImageBitmap) {
        _captureImage.update { image }
    }

    fun reset() {
        _captureImage.update { null }
    }
}