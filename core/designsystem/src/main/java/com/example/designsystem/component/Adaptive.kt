package com.example.designsystem.component

import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Helpers to make screens work on phones, landscape, foldables and tablets
 * without extra dependencies (no window-size-class library needed).
 */
object AdaptiveDefaults {
    /** Comfortable width for forms and single-column content on big screens. */
    val FormMaxWidth = 640.dp

    /** Max width for grids/lists so cards do not stretch edge-to-edge on tablets. */
    val GridMaxWidth = 1100.dp

    /** Below this height a landscape screen is treated as "short" (typical phone in landscape). */
    val ShortHeight = 480.dp
}

/**
 * Fills the available width up to [max] and centers itself when the screen is wider.
 * Height constraints are left untouched, so `fillMaxSize().centeredMaxWidth()` still fills the height.
 */
fun Modifier.centeredMaxWidth(max: Dp = AdaptiveDefaults.FormMaxWidth): Modifier = this
    .wrapContentWidth(Alignment.CenterHorizontally)
    .widthIn(max = max)
    .fillMaxWidth()

/** True when there is clearly more room side by side than top to bottom (landscape phones, tablets). */
val BoxWithConstraintsScope.isWideLayout: Boolean
    get() = maxWidth > maxHeight && maxWidth >= 560.dp

/** True for landscape phones, where vertical space is scarce. */
val BoxWithConstraintsScope.isShortLayout: Boolean
    get() = maxHeight < AdaptiveDefaults.ShortHeight
