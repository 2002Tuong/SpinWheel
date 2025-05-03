package com.example.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.ui.R

@Composable
fun RankingMedal(
    ranking: Int,
    modifier: Modifier = Modifier
) {
    var size = Pair(25.dp, 32.dp)
    val resId = when (ranking) {
        1 -> {
            size = Pair(size.first * 1.3f, size.second * 1.3f)
            R.drawable.gold_medal
        }

        2 -> {
            size = Pair(size.first * 1.2f, size.second * 1.2f)
            R.drawable.silver_medal
        }

        3 -> R.drawable.bronze_medal
        else -> R.drawable.bronze_medal
    }
    val density = LocalDensity.current
    val widthByPixel = with(density) { size.first.toPx() }
    val heightByPixel = with(density) { size.second.toPx() }
    Image(
        painter = painterResource(id = resId),
        contentDescription = null,
        modifier = modifier
            .size(size.first, size.second)
            .offset {
                IntOffset(-widthByPixel.toInt() / 2, -heightByPixel.toInt())
            },
        contentScale = ContentScale.Crop
    )
}