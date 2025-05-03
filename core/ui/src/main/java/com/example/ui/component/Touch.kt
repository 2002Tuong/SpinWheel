package com.example.ui.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.EaseOutQuad
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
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
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

fun Modifier.multipleTouchHandle(
    fingerTouchState: FingerTouchState,
    colorSelected: () -> Color,
    onFingerUp: (Color) -> Unit,
    enable: Boolean = true,
) = composed {
    this.pointerInput(enable) {
        awaitPointerEventScope {
            while (enable) {
                val event = awaitPointerEvent()
                val eventChanges = event.changes.filter { it.pressed && !it.isConsumed}
                if (eventChanges.size > fingerTouchState.size() ) {
                    val lastItem = eventChanges.last()
                    fingerTouchState.addNewPoint(lastItem.position, colorSelected())
                } else if(eventChanges.size == fingerTouchState.size()) {
                    fingerTouchState.update(eventChanges.map { it.position })
                } else {
                    fingerTouchState.remove(eventChanges.map { it.position })
                    fingerTouchState.removeColor.forEach { onFingerUp(it) }
                }

                eventChanges.forEach { it.consume() }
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
) = composed {
    drawBehind {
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

fun DrawScope.drawFingerPointer(
    color: Color,
    center: Offset,
    size: Float,
    motionBorder: Float,
) {

    drawCircle(color = neutral_100, radius = size * motionBorder * 1.25f, center = center)
    drawCircle(color = neutral_200, radius = size * motionBorder, center = center)
    drawCircle(color = color, radius = size, center = center )


}

data class FingerTouchPoint(
    val position: Offset,
    val color: Color,
    //Radius of inside circle
    val size: Float = 100f,
    val animatable: Animatable<Float, AnimationVector1D>
)

class FingerTouchState(
    val scope: CoroutineScope
) {
    private val state = mutableStateListOf<FingerTouchPoint>()
    val listFingerPoint get() =  state.toList()
    lateinit var removeColor: List<Color>
        private set
    fun addNewPoint(offset: Offset, color: Color) {
        val animatable = Animatable(1f)
        scope.launch {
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
        val newFingerTouch =
            FingerTouchPoint(position = offset, color = color, animatable = animatable)
        state.add(newFingerTouch)
    }

    fun remove(offsets: List<Offset>) {
        val removeKey = state.filter { !offsets.contains(it.position) }
        removeColor = removeKey.map { it.color }
        state.removeAll(removeKey)
    }

    fun update(offsets: List<Offset>) {
        var index = -1
        for(item in state) {
            index++
            if(item.position == offsets[index]) {
                continue
            } else {
                state[index] = state[index].copy(position = offsets[index])
            }
        }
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

