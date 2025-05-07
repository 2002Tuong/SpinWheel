package com.example.touch.screen.dare.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.example.model.Dare
import com.example.ui.R

@Composable
fun ItemDare(
    dare: Dare,
    isFlipped: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)

    ) {
        Image(
            painter = painterResource(R.drawable.bg_item_dare),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Text(
            dare.question,
            style = MaterialTheme.typography.bodyMedium,
            overflow = TextOverflow.Visible,
            textAlign = TextAlign.Center
        )

        AnimatedVisibility(!isFlipped) {
            Image(
                painter = painterResource(R.drawable.bg_overlay_dare),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
    }
}