package com.example.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.core.content.ContextCompat
import com.example.designsystem.theme.neutral_200
import com.example.ui.R
import com.example.ui.model.ConnectedComponent
import com.example.ui.utils.Constants

@Composable
fun Rank(
    rank: Int,
    position: Offset,
    modifier: Modifier = Modifier

) {
    val imageResource = when(rank) {
        1 -> R.drawable.gold_medal
        2 -> R.drawable.silver_medal
        3 -> R.drawable.bronze_medal
        else -> null
    }

    val density = LocalDensity.current
    val context = LocalContext.current
    imageResource?.let {

        val drawable = remember { ContextCompat.getDrawable(context, it) }
        val width = drawable?.intrinsicWidth ?: 25
        val height = drawable?.intrinsicWidth ?: 32
        Image(
            painter = painterResource(id = it),
            contentDescription = null,
            modifier = modifier.
            offset(with(density) {(position.x - width / 2).toDp()},
                with(density) {(position.y - Constants.MAXIMUM_RADIUS - height - 10).toDp()}
            )
        )
    }
}

@Composable
fun RankText(
    rank: Int,
    offset: Offset,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val text = rank.toString()

    val textLayoutResult = textMeasurer.measure(
        text = text,
        style = MaterialTheme.typography.titleLarge,
    )

    val textWidth = textLayoutResult.size.width
    val textHeight = textLayoutResult.size.height
    val density = LocalDensity.current
    Text(
        rank.toString(),
        color = neutral_200,
        modifier = modifier.offset(
            x = with(density) { (offset.x - textWidth/2).toDp() },
            y = with(density) { (offset.y - textHeight/2).toDp()}
        ),
    )
}

@Composable
fun WinnerText(
    offset: Offset,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val text = stringResource(R.string.winner)
    val textLayoutResult = textMeasurer.measure(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
    )

    val textWidth = textLayoutResult.size.width
    val textHeight = textLayoutResult.size.height

    val density = LocalDensity.current
    Text(
        stringResource(R.string.winner),
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier.offset(
            x = with(density) { (offset.x - textWidth/2).toDp() },
            y = with(density) { (offset.y - Constants.MAXIMUM_RADIUS - textHeight - 10).toDp()}
        ),
    )
}

@Composable
fun ConnectedComponents(
    connectedComponents: List<ConnectedComponent>,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        connectedComponents.forEach {
            drawConnectedComponent(it)
        }
    }
}

fun DrawScope.drawConnectLine(
    point1: Offset,
    point2: Offset,
    color: Color
) {
    drawLine(
        color = color,
        start = point1,
        end = point2,
        strokeWidth = 1f)
}

fun DrawScope.drawConnectedComponent(connectedComponent: ConnectedComponent) {
    val (color, point) = connectedComponent
    if(point.size <= 1) {
        return
    }

    point.forEachIndexed { index, position ->
        drawCircle(color, Constants.MINIMUM_RADIUS, position)
        if(index == point.size - 1) {
            drawConnectLine(point[index], point[0], color)
            return@forEachIndexed
        }
        drawConnectLine(point[index], point[index+1], color)
    }
}