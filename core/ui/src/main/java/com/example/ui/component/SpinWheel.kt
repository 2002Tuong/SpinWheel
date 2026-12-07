package com.example.ui.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutQuad
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.designsystem.theme.SpinWheelTheme
import com.example.model.Option
import com.example.model.Roulette
import com.example.utils.chooseTextColor
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import com.example.designsystem.theme.cartoonInk
import com.example.designsystem.theme.cartoonPink
import com.example.designsystem.theme.cartoonRed
import com.example.designsystem.theme.cartoonSunLight
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.tan
import kotlin.random.Random

@Composable
private fun SpinWheelContent(
    roulette: Roulette,
    modifier: Modifier = Modifier,
) {
    val textMeasurer = rememberTextMeasurer()
    val textStyle = MaterialTheme.typography.bodySmall

    // Expand options by quantity once per roulette instead of on every draw.
    val slices = remember(roulette.options) { roulette.toSlices() }

    Spacer(
        modifier = modifier.drawWithCache {
            // Everything here is recomputed only when size or captured state changes,
            // not on every frame / recomposition. Measuring text was the costliest part.
            val anglePerSlice = 360f / slices.size.coerceAtLeast(1)
            val fontSize = fontSliceTextSize(size)
            val sliceTextStyle = textStyle.copy(fontSize = fontSize)
            val textHeight = sliceTextStyle.lineHeight.toPx()
            val sweepAngleRadian = anglePerSlice * PI / 180
            // Keep labels clear of the pointer hub drawn in the middle of the wheel.
            val moveOffsetAlongXAxis = maxOf(
                (textHeight / (2.0f * tan(sweepAngleRadian / 2)) + offSetDOF(sweepAngleRadian)).toFloat(),
                26.dp.toPx()
            )
            val maxTextWidth = (size.width / 2 - moveOffsetAlongXAxis).toInt().coerceAtLeast(0)
            val layouts = slices.map { slice ->
                textMeasurer.measure(
                    slice.text,
                    style = sliceTextStyle,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1,
                    constraints = Constraints.fixedWidth(maxTextWidth)
                )
            }

            val rimWidth = 8.dp.toPx()
            val separatorWidth = 2.dp.toPx()
            val radius = size.minDimension / 2
            val studRadius = 3.dp.toPx()
            val studCount = 16

            onDrawBehind {
                slices.forEachIndexed { index, slice ->
                    drawSpinWheelSlice(
                        startAngle = index * anglePerSlice,
                        sweepAngle = anglePerSlice,
                        color = slice.color,
                        textLayout = layouts[index],
                        textHeight = textHeight,
                        textOffsetX = moveOffsetAlongXAxis,
                    )
                }
                // White separators between pieces
                if (slices.size > 1) {
                    slices.indices.forEach { index ->
                        val angle = Math.toRadians((index * anglePerSlice).toDouble())
                        drawLine(
                            color = Color.White,
                            start = center,
                            end = center + Offset(
                                (cos(angle) * radius).toFloat(),
                                (sin(angle) * radius).toFloat()
                            ),
                            strokeWidth = separatorWidth,
                        )
                    }
                }
                // Thick ink rim with little light "studs", like a fairground wheel
                drawCircle(
                    color = cartoonInk,
                    radius = radius - rimWidth / 2,
                    style = Stroke(width = rimWidth)
                )
                repeat(studCount) { i ->
                    val angle = 2 * PI * i / studCount
                    drawCircle(
                        color = cartoonSunLight,
                        radius = studRadius,
                        center = center + Offset(
                            (cos(angle) * (radius - rimWidth / 2)).toFloat(),
                            (sin(angle) * (radius - rimWidth / 2)).toFloat()
                        )
                    )
                }
            }
        }
    )
}

@Composable
private fun WheelPointer(modifier: Modifier = Modifier) {
    Spacer(
        modifier = modifier.drawWithCache {
            val hub = size.minDimension * 0.28f
            val outline = 3.dp.toPx()
            // CacheDrawScope has no `center`, compute it from the size.
            val cx = size.width / 2
            val cy = size.height / 2
            val arrow = Path().apply {
                moveTo(cx + size.width / 2, cy)              // tip, 3 o'clock
                lineTo(cx + hub * 0.2f, cy - hub * 0.85f)
                lineTo(cx + hub * 0.2f, cy + hub * 0.85f)
                close()
            }
            onDrawBehind {
                drawPath(arrow, cartoonRed)
                drawPath(arrow, cartoonInk, style = Stroke(width = outline, join = StrokeJoin.Round))
                drawCircle(Color.White, radius = hub, center = center)
                drawCircle(cartoonInk, radius = hub, center = center, style = Stroke(width = outline))
                drawCircle(cartoonPink, radius = hub * 0.45f, center = center)
            }
        }
    )
}

private data class WheelSlice(val text: String, val color: Color)

private fun Roulette.toSlices(): List<WheelSlice> =
    options.flatMap { option -> List(option.quantity) { WheelSlice(option.option, Color(option.color)) } }

/** Total number of pieces drawn on the wheel (an option with quantity 3 takes 3 pieces). */
fun Roulette.pieceCount(): Int = options.sumOf { it.quantity }

@Composable
fun SpinWheel(
    spinState: SpinWheelState,
    roulette: Roulette,
    modifier: Modifier = Modifier) {

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        SpinWheelContent(
            roulette,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .graphicsLayer {
                    rotationZ = spinState.rotate.value
                }
        )

        // The pointer stays still in the middle and points to 3 o'clock (0 degrees),
        // which is where resultIndexFor() reads the winning piece.
        WheelPointer(modifier = Modifier.size(72.dp))
    }


}


class SpinWheelState(
    internal val pieCount: Int,
    private val durationMillis: Int,
    private val delayMillis: Int,
    private val rotationPerSecond: Float,
    private val easing: Easing,
    private val startDegree: Float,
    onFinished: (Int) -> Unit,
    private val resultDegree: Float? = null,
) {
    // Updated from composition so a recomposed screen never calls a stale callback.
    internal var onFinished: (Int) -> Unit = onFinished
    private val rotateAnimatable = Animatable(startDegree)
    private var spinnedState by mutableStateOf(SpinState.Stopped)
    internal val rotate = derivedStateOf { rotateAnimatable.value }

    val isSpinning: Boolean get() = spinnedState == SpinState.Running

    suspend fun spin() {
        if(spinnedState == SpinState.Running) {
            return
        }
        spinnedState = SpinState.Running
        val randomRotationDegree = randomRotationDegree()
        val destinationAngle =rotate.value + (360f * rotationPerSecond *  durationMillis / 1000) + (resultDegree ?: randomRotationDegree)
        rotateAnimatable.animateTo(
            destinationAngle,
            animationSpec = tween(
                durationMillis = durationMillis,
                delayMillis = delayMillis,
                easing = easing)
        )

        spinnedState = SpinState.Stopped
        onFinished(resultIndexFor(destinationAngle, pieCount))
    }

    private fun randomRotationDegree(): Float {
        return Random.nextInt(360).toFloat()
    }
}

/**
 * Index of the piece under the pointer (at 0°) after the wheel rotated [rotationDegree] clockwise.
 * Pieces are drawn clockwise starting at 0°.
 */
internal fun resultIndexFor(rotationDegree: Float, pieCount: Int): Int {
    val pieDegree = 360f / pieCount
    val normalized = ((rotationDegree % 360f) + 360f) % 360f
    val quotient = ceil((360f - normalized) / pieDegree).toInt()
    return (quotient - 1).coerceIn(0, pieCount - 1)
}

@Composable
fun rememberSpinWheelState(
    pieCount: Int,
    durationMillis: Int = 5000,
    delayMillis: Int = 100,
    rotationPerSecond: Float = 1f,
    easing: Easing = EaseOutQuad,
    startDegree: Float = 0f,
    onFinished: (Int) -> Unit = {},
    resultDegree: Float? = null,
): SpinWheelState = remember(pieCount) {
    SpinWheelState(
        pieCount = pieCount,
        durationMillis = durationMillis,
        delayMillis = delayMillis,
        rotationPerSecond,
        easing,
        startDegree,
        onFinished,
        resultDegree
    ) }.also { it.onFinished = onFinished }


internal fun DrawScope.drawSpinWheelSlice(
    startAngle: Float,
    sweepAngle: Float,
    color: Color,
    textLayout: TextLayoutResult,
    textHeight: Float,
    textOffsetX: Float,
) {
    drawArc(
        color = color,
        startAngle = startAngle,
        sweepAngle = sweepAngle,
        useCenter = true,
    )

    /*Draw text along with the Slice
     * First, navigate to center of SpinWheel
     * Second, rotate the Text along with direction of Piece
     * Finally, translate the Text to make it inside the Piece
     */
    translate(center.x, center.y) {
        rotate(degrees = startAngle + sweepAngle / 2, pivot = Offset.Zero) {
            translate(left = textOffsetX, top = -textHeight / 2.0f) {
                drawText(textLayout, color = chooseTextColor(color))
            }
        }
    }
}

private enum class SpinState {
    Running, Stopped
}

private fun fontSliceTextSize(size: Size): TextUnit {
    // Size is in px; scale labels up on big wheels (tablets, landscape) so they stay readable.
    return when {
        size.width < 500 -> 10.sp
        size.width < 1000 -> 14.sp
        size.width < 1400 -> 18.sp
        else -> 22.sp
    }
}
private fun offSetDOF(angleRadian: Double ): Float {
    return when {
        angleRadian >= PI -> 70f
        angleRadian >= PI/2 -> 50f
        else -> 10f
    }
}

val testRoulette = Roulette(
    name = "test01",
    options = listOf(
        Option("123", 0xFFcc00aa),
        Option("568538", 0xFF3348ff),
        Option("123592", 0xFF66fdff),
        Option("232312142", 0xFF55ff00),
        Option("23", 0xFFfff600),
        Option("1", 0xFFec3939),
    )
)

@Preview
@Composable
fun SpinWheelSlicePreview() {
    SpinWheelTheme {
        SpinWheelContent(
            roulette = testRoulette,
        )
    }
}
