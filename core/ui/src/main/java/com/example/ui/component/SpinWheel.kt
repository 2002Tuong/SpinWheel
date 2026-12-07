package com.example.ui.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutQuad
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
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
import com.example.designsystem.theme.orange_300
import com.example.model.Option
import com.example.model.Roulette
import com.example.ui.R
import com.example.utils.chooseTextColor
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
    val backgroundColor = MaterialTheme.colorScheme.background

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
            val moveOffsetAlongXAxis =
                (textHeight / (2.0f * tan(sweepAngleRadian / 2)) + offSetDOF(sweepAngleRadian)).toFloat()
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

            onDrawBehind {
                drawCircle(color = backgroundColor, style = Stroke(width = 20f))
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
                drawCircle(color = Color.White, radius = 20f)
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

        Image(
            painter = painterResource(R.drawable.pointing),
            contentDescription = null,
            modifier = Modifier.size(30.dp).rotate(-90f).offset(y = 5.dp),
            colorFilter = ColorFilter.tint(orange_300)
        )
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
    return when {
        size.width < 500 -> 10.sp
        else -> 14.sp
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
