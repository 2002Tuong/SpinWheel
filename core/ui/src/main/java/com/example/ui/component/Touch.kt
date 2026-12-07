package com.example.ui.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.EaseOutQuad
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.designsystem.theme.cartoonInk
import androidx.compose.ui.input.pointer.pointerInput
import com.example.designsystem.theme.neutral_100
import com.example.designsystem.theme.neutral_200
import com.example.designsystem.theme.orange_300
import com.example.designsystem.theme.orange_600
import com.example.designsystem.theme.pink_300
import com.example.designsystem.theme.pink_500
import com.example.designsystem.theme.pink_800
import com.example.designsystem.theme.purple_400
import com.example.designsystem.theme.purple_800
import com.example.designsystem.theme.red_100
import com.example.designsystem.theme.red_400
import com.example.designsystem.theme.red_700
import com.example.designsystem.theme.yellow_200
import com.example.designsystem.theme.yellow_500
import com.example.designsystem.theme.yellow_700
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

fun Modifier.multipleTouchHandle(
    fingerTouchState: FingerTouchState,
    colorSelected: () -> Color,
    onFingerUp: (Color) -> Unit,
    enable: Boolean = true,
): Modifier = if (!enable) this else this.pointerInput(fingerTouchState) {
    // Track every finger by its PointerId. The old version matched fingers by position and
    // by list size, so lifting a finger that was not the last one removed/moved the wrong point.
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent()
            event.changes.forEach { change ->
                val id = change.id.value
                when {
                    change.pressed && !fingerTouchState.contains(id) ->
                        fingerTouchState.addNewPoint(id, change.position, colorSelected())

                    change.pressed ->
                        fingerTouchState.move(id, change.position)

                    else ->
                        fingerTouchState.remove(id)?.let { onFingerUp(it.color) }
                }
                change.consume()
            }
        }
    }
}

@Composable
fun DrawPointingPosition(
    fingerTouchState: FingerTouchState,
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.Canvas(modifier = modifier) {
        fingerTouchState.listFingerPoint.forEach { item ->
            drawFingerPointer(
                color = item.color,
                center = item.position,
                size = item.size,
                motionBorder = item.animatable.value,
            )
        }
    }
}

fun Modifier.drawPointingPosition(
    fingerTouchState: FingerTouchState,
) = this.drawBehind {
    fingerTouchState.listFingerPoint.forEach { item ->
        drawFingerPointer(
            color = item.color,
            center = item.position,
            size = item.size,
            motionBorder = item.animatable.value,
        )
    }
}

fun DrawScope.drawFingerPointer(
    color: Color,
    center: Offset,
    size: Float,
    motionBorder: Float,
) {

    // Soft pulsing halo in the finger's own color, then a chunky outlined disc.
    drawCircle(color = color.copy(alpha = 0.25f), radius = size * motionBorder * 1.25f, center = center)
    drawCircle(color = color.copy(alpha = 0.45f), radius = size * motionBorder, center = center)
    drawCircle(color = color, radius = size, center = center)
    drawCircle(color = cartoonInk, radius = size, center = center, style = Stroke(width = 6f))


}

@Stable
class FingerTouchPoint internal constructor(
    val id: Long,
    position: Offset,
    val color: Color,
    //Radius of inside circle
    val size: Float = 100f,
    val animatable: Animatable<Float, AnimationVector1D>,
    internal val animationJob: Job,
) {
    // Mutable state: moving a finger only invalidates drawing, the list itself is untouched.
    var position by mutableStateOf(position)
        internal set
}

class FingerTouchState(
    val scope: CoroutineScope
) {
    private val state = mutableStateListOf<FingerTouchPoint>()

    /** Live, read-only view. Use [snapshot] when the list must not change afterwards. */
    val listFingerPoint: List<FingerTouchPoint> get() = state

    fun snapshot(): List<FingerTouchPoint> = state.toList()

    fun contains(id: Long) = state.any { it.id == id }

    fun addNewPoint(id: Long, offset: Offset, color: Color) {
        val animatable = Animatable(1f)
        val job = scope.launch {
            animatable.animateTo(
                targetValue = 1.2f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = 0.3.seconds.inWholeMilliseconds.toInt(),
                        easing = EaseOutQuad
                    ),
                    repeatMode = RepeatMode.Reverse
                ))
        }
        state.add(
            FingerTouchPoint(
                id = id,
                position = offset,
                color = color,
                animatable = animatable,
                animationJob = job
            )
        )
    }

    fun move(id: Long, offset: Offset) {
        state.firstOrNull { it.id == id }?.position = offset
    }

    /** Removes the finger and stops its pulse animation (it used to run forever). */
    fun remove(id: Long): FingerTouchPoint? {
        val index = state.indexOfFirst { it.id == id }
        if (index < 0) return null
        return state.removeAt(index).also { it.animationJob.cancel() }
    }

    fun size() = state.size

}

@Composable
fun rememberFingerTouchState(
    scope: CoroutineScope = rememberCoroutineScope()
): FingerTouchState = remember{FingerTouchState(scope)}

private val colors = listOf(
    Color.Red,
    Color.Blue,
    Color.Cyan,
    Color.Green,
    Color.Magenta,
    orange_300,
    orange_600,
    yellow_500,
    yellow_200,
    yellow_700,
    pink_300,
    pink_500,
    pink_800,
    red_100,
    red_400,
    red_700,
    purple_400,
    purple_800
)

