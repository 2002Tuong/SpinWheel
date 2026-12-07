package com.example.ui.model

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import com.example.designsystem.theme.Color16
import com.example.designsystem.theme.pickerColor
import com.example.designsystem.theme.white
import com.example.ui.R
import com.example.ui.component.FingerTouchPoint
import com.example.ui.component.RankingMedal
import kotlin.random.Random

interface FingerPointHandler<T> {
    /**
        Select color for each finger point
     */
    fun randomnize(): Color

    /**
     *  handle each activity of each feature
     *  params: base on the feature
     */
    fun action(finger: List<FingerTouchPoint>, param: Int = 1): T

    /**
     * draw UI when [action] finished
     */
    @Composable
    fun DrawUI(
        modifier: Modifier
    )

    /**
     * When finger up
     */
    fun onFingerUp(color: Color)
}

class Ranking : FingerPointHandler<List<FingerTouchPoint>> {
    private val pickedColor = mutableListOf<Color>()
    private var currentColor: Color? = null
    override fun randomnize(): Color {
        currentColor = try {
            pickerColor.filter { !pickedColor.contains(it) }.random()
        } catch (e: NoSuchElementException) {
            throw Exception("Too many players! The maximum is ${pickerColor.size}")
        }
        pickedColor.add(currentColor!!)
        return currentColor!!
    }

    private var result: List<FingerTouchPoint> = emptyList()
    override fun action(finger: List<FingerTouchPoint>, param: Int): List<FingerTouchPoint> {
        result = finger.shuffled().filterIndexed { index, _ -> index <= 2 }
        return result
    }

    @Composable
    override fun DrawUI(
        modifier: Modifier
    ) {
        val textMeasurer = rememberTextMeasurer()
        val style = MaterialTheme.typography.bodyLarge
        result.forEachIndexed { index, it ->
            val textLayoutResult = remember(index, style) {
                textMeasurer.measure((index + 1).toString(), style = style)
            }
            val height = textLayoutResult.size.height
            val width = textLayoutResult.size.width
            Text((index + 1).toString(),
                style = MaterialTheme.typography.bodyLarge,
                color = Color16,
                modifier = Modifier.offset {
                    val pos = it.position
                    IntOffset(pos.x.toInt() - width / 2, (pos.y - height.toFloat() / 2).toInt())
                })

            RankingMedal(
                ranking = (index + 1),
                modifier = Modifier.offset {
                    val pos = it.position
                    val size = it.size
                    IntOffset(
                        pos.x.toInt(),
                        (pos.y - size * it.animatable.targetValue * 1.26f).toInt()
                    )
                }
            )
        }
    }

    override fun onFingerUp(color: Color) {
        pickedColor.remove(color)
    }
}

class ChooseNumber : FingerPointHandler<List<FingerTouchPoint>> {

    private val pickedColor = mutableListOf<Color>()
    private var currentColor: Color? = null

    override fun randomnize(): Color {
        currentColor = try {
            pickerColor.filter { !pickedColor.contains(it) }.random()
        } catch (e: NoSuchElementException) {
            throw Exception("Too many players! The maximum is ${pickerColor.size}")
        }
        pickedColor.add(currentColor!!)
        return currentColor!!
    }

    private var result: List<FingerTouchPoint> = emptyList()
    override fun action(finger: List<FingerTouchPoint>, param: Int): List<FingerTouchPoint> {
        val chooseItem = finger.shuffled().take(param)
        result = chooseItem
        return chooseItem
    }

    @Composable
    override fun DrawUI(
        modifier: Modifier
    ) {
        val textMeasurer = rememberTextMeasurer()
        val textLayoutResult = textMeasurer.measure(
            stringResource(R.string.winner),
            style = MaterialTheme.typography.bodyMedium
        )

        val width = textLayoutResult.size.width
        val height = textLayoutResult.size.height
        result.forEach {
            Text(stringResource(R.string.winner),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .offset {
                        val pos = it.position
                        val size = it.size
                        IntOffset(
                            pos.x.toInt() - width / 2,
                            (pos.y - size * it.animatable.value * 1.26f - height.toFloat()).toInt()
                        )
                    }
            )
        }
    }

    override fun onFingerUp(color: Color) {
        // Was remove(currentColor): it freed the most recently picked color instead of the
        // lifted finger's one, so the palette ran out ("Reach limit") after a few rounds.
        pickedColor.remove(color)
    }
}

class HomoGraft : FingerPointHandler<Map<List<FingerTouchPoint>, Color>> {
    override fun randomnize(): Color {
        return white
    }

    private var result: Map<List<FingerTouchPoint>, Color> = emptyMap()
    override fun action(
        finger: List<FingerTouchPoint>,
        param: Int
    ): Map<List<FingerTouchPoint>, Color> {
        if (finger.size < param) {
            throw Exception("Need at least $param players for $param teams")
        }
        val res = MutableList(param) { mutableListOf<FingerTouchPoint>() }
        finger.forEach {
            val group = Random.nextInt(0, param)
            res[group].add(it)
        }

        val selectedColor = pickerColor.shuffled().take(param)
        result = res.zip(selectedColor).toMap()
        return result
    }

    @Composable
    override fun DrawUI(
        modifier: Modifier
    ) {

        Canvas(modifier) {
            result.keys.forEach { component ->
                val color = result[component]!!
                component.forEachIndexed { index, item ->
                    val item2 = component[(index + 1) % component.size]

                    drawLine(
                        color = color,
                        start = item.position,
                        end = item2.position,
                        strokeWidth = 20f
                    )

                    drawCircle(
                        color = color,
                        center = item.position,
                        radius = item.size,
                    )
                }

            }
        }
    }

    override fun onFingerUp(color: Color) {

    }
}