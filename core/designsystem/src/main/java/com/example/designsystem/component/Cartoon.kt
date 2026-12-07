package com.example.designsystem.component

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.designsystem.theme.SpinWheelTheme
import com.example.designsystem.theme.cartoonCream
import com.example.designsystem.theme.cartoonCreamDot
import com.example.designsystem.theme.cartoonInk
import com.example.designsystem.theme.cartoonMint
import com.example.designsystem.theme.cartoonSky

/**
 * Building blocks of the cartoon look: thick ink outline + a hard, un-blurred drop shadow.
 * Pressing a [CartoonSurface] pushes it "into" its shadow, like a physical button.
 */
object CartoonDefaults {
    val BorderWidth = 2.5.dp
    val ShadowOffset = 4.dp
    val ButtonMinHeight = 52.dp
    val ButtonPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
    val IconButtonSize = 48.dp
}

/** Draws a solid ink copy of [shape] shifted by [offset] behind the content. */
fun Modifier.cartoonShadow(
    shape: Shape,
    offset: Dp = CartoonDefaults.ShadowOffset,
    color: Color = cartoonInk,
): Modifier = this.drawBehind {
    if (offset <= 0.dp) return@drawBehind
    val outline = shape.createOutline(size, layoutDirection, this)
    val px = offset.toPx()
    translate(px, px) { drawOutline(outline, color) }
}

/** Shadow + clip + fill + outline, in that order. */
fun Modifier.cartoonCard(
    color: Color,
    shape: Shape,
    shadowOffset: Dp = CartoonDefaults.ShadowOffset,
    borderWidth: Dp = CartoonDefaults.BorderWidth,
): Modifier = this
    .cartoonShadow(shape, shadowOffset)
    .clip(shape)
    .background(color)
    .border(borderWidth, cartoonInk, shape)

/**
 * A pressable cartoon surface. The shadow stays in place while the face slides into it,
 * so the press feels physical without any ripple.
 */
@Composable
fun CartoonSurface(
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = cartoonInk,
    shape: Shape = MaterialTheme.shapes.large,
    enabled: Boolean = true,
    shadowOffset: Dp = CartoonDefaults.ShadowOffset,
    contentAlignment: Alignment = Alignment.TopStart,
    content: @Composable BoxScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressDepth by animateDpAsState(
        targetValue = if (pressed && enabled && onClick != null) shadowOffset else 0.dp,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 1200f),
        label = "cartoonPress"
    )

    Box(
        modifier = modifier
            .cartoonShadow(shape, shadowOffset)
            .graphicsLayer {
                translationX = pressDepth.toPx()
                translationY = pressDepth.toPx()
                alpha = if (enabled) 1f else 0.5f
            }
            .clip(shape)
            .background(color)
            .border(CartoonDefaults.BorderWidth, cartoonInk, shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        enabled = enabled,
                        role = Role.Button,
                        onClick = onClick
                    )
                } else Modifier
            ),
        contentAlignment = contentAlignment,
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            content()
        }
    }
}

@Composable
fun CartoonButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = cartoonInk,
    shape: Shape = MaterialTheme.shapes.medium,
    enabled: Boolean = true,
    contentPadding: PaddingValues = CartoonDefaults.ButtonPadding,
    content: @Composable () -> Unit,
) {
    CartoonSurface(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = CartoonDefaults.ButtonMinHeight),
        color = color,
        contentColor = contentColor,
        shape = shape,
        enabled = enabled,
        contentAlignment = Alignment.Center,
    ) {
        ProvideTextStyle(MaterialTheme.typography.titleMedium) {
            Row(
                modifier = Modifier.padding(contentPadding),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                content()
            }
        }
    }
}

@Composable
fun CartoonIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = cartoonInk,
    enabled: Boolean = true,
    size: Dp = CartoonDefaults.IconButtonSize,
    content: @Composable () -> Unit,
) {
    CartoonSurface(
        onClick = onClick,
        modifier = modifier.size(size),
        color = color,
        contentColor = contentColor,
        shape = CircleShape,
        enabled = enabled,
        shadowOffset = 3.dp,
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

/**
 * App-wide background: warm cream with a soft polka-dot pattern.
 * The dots are computed once per size thanks to drawWithCache.
 */
fun Modifier.cartoonBackground(
    color: Color = cartoonCream,
    dotColor: Color = cartoonCreamDot,
): Modifier = this
    .background(color)
    .drawWithCache {
        val spacing = 36.dp.toPx()
        val radius = 4.dp.toPx()
        // Read the canvas size here: inside buildList, `size` would mean the list's size.
        val canvasWidth = size.width
        val canvasHeight = size.height
        val dots = buildList {
            var row = 0
            var y = spacing / 2
            while (y < canvasHeight + spacing) {
                var x = if (row % 2 == 0) spacing / 2 else spacing
                while (x < canvasWidth + spacing) {
                    add(Offset(x, y))
                    x += spacing
                }
                y += spacing
                row++
            }
        }
        onDrawBehind {
            dots.forEach { drawCircle(dotColor, radius, it) }
        }
    }

@Preview
@Composable
private fun CartoonPreview() {
    SpinWheelTheme {
        Column(
            modifier = Modifier
                .cartoonBackground()
                .padding(24.dp)
        ) {
            CartoonButton(onClick = {}, modifier = Modifier.fillMaxWidth()) { Text("SPIN!") }
            Spacer(Modifier.height(16.dp))
            CartoonButton(onClick = {}, color = cartoonSky) { Text("Secondary") }
            Spacer(Modifier.height(16.dp))
            CartoonIconButton(onClick = {}, color = cartoonMint) { Text("?") }
        }
    }
}
