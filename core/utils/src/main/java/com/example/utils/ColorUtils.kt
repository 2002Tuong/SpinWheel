package com.example.utils

import androidx.compose.ui.graphics.Color
import com.example.designsystem.theme.black
import com.example.designsystem.theme.white
import kotlin.math.pow

/**
 * Calculate contrast ratio between two colors
 */

private fun calculateGammaCorrected(value: Float): Float {
    //Normalization value
    val normalizedValue = value / 255f
    return when {
        normalizedValue <= 0.04045 -> normalizedValue / 12.92f
        else -> ((normalizedValue + 0.055f) / 1.055f).pow(2.4f)

    }
}

private fun calculateLuminance(color: Color): Float {
    val gammaCorrectedRed = calculateGammaCorrected(color.red)
    val gammaCorrectedGreen = calculateGammaCorrected(color.green)
    val gammaCorrectedBlue = calculateGammaCorrected(color.blue)

    return 0.2126f * gammaCorrectedRed + 0.7152f * gammaCorrectedGreen + 0.0722f * gammaCorrectedBlue
}

private fun calculateContrastRatio(color1: Color, color2: Color): Float {
    val l1 = calculateLuminance(color1)
    val l2 = calculateLuminance(color2)
    return if(l1 > l2) {
        (l1 + 0.05f) / (l2 + 0.05f)
    } else {
        (l2 + 0.05f) / (l1 + 0.05f)
    }
}

fun chooseTextColor(color: Color): Color {
    val whiteTextContrastRatio = calculateContrastRatio(color, white)
    val blackTextContrastRatio = calculateContrastRatio(color, black)
    return if(whiteTextContrastRatio > blackTextContrastRatio) {
        white
    } else {
        black
    }
}

fun Color.toAARRGGBBLong(): Long {
    val alpha = (this.alpha * 255).toInt() and 0xFF
    val red = (this.red * 255).toInt() and 0xFF
    val green = (this.green * 255).toInt() and 0xFF
    val blue = (this.blue * 255).toInt() and 0xFF

    return ((alpha.toLong() and 0xFF) shl 24) or
            ((red.toLong() and 0xFF) shl 16) or
            ((green.toLong() and 0xFF) shl 8) or
            (blue.toLong() and 0xFF)
}