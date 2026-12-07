package com.example.designsystem.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// A single, always-light cartoon scheme. Dynamic color (wallpaper based) is off by default:
// it replaced the brand colors with random wallpaper tones, which is why screens looked inconsistent.
private val CartoonColorScheme = lightColorScheme(
    primary = cartoonPink,
    onPrimary = cartoonInk,
    primaryContainer = cartoonPinkLight,
    onPrimaryContainer = cartoonInk,
    secondary = cartoonSky,
    onSecondary = cartoonInk,
    secondaryContainer = cartoonSkyLight,
    onSecondaryContainer = cartoonInk,
    tertiary = cartoonSun,
    onTertiary = cartoonInk,
    tertiaryContainer = cartoonSunLight,
    onTertiaryContainer = cartoonInk,
    background = cartoonCream,
    onBackground = cartoonInk,
    surface = Color.White,
    onSurface = cartoonInk,
    surfaceVariant = cartoonCreamDot,
    onSurfaceVariant = cartoonInk,
    outline = cartoonInk,
    error = cartoonRed,
    onError = Color.White,
)

@Composable
fun SpinWheelTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        else -> CartoonColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = true
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                window.isNavigationBarContrastEnforced = false
            } else {
                @Suppress("DEPRECATION")
                window.navigationBarColor = Color.Transparent.toArgb()
            }
            insetsController.isAppearanceLightNavigationBars = true
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SpinWheelTypography,
        shapes = SpinWheelShape,
        content = content
    )
}