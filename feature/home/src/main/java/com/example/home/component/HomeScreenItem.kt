package com.example.home.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.designsystem.component.CartoonSurface
import com.example.designsystem.component.cartoonCard
import com.example.designsystem.theme.SpinWheelTheme
import com.example.designsystem.theme.cartoonPink
import com.example.home.R
import com.example.ui.model.Game
import com.example.ui.model.GameType

/** A chunky, colorful game card: round thumbnail on top, title, short description, "Play" pill. */
@Composable
internal fun HomeScreenItem(
    gameType: GameType,
    color: Color,
    navigateToGame: (GameType) -> Unit,
    modifier: Modifier = Modifier,
) {
    CartoonSurface(
        onClick = { navigateToGame(gameType) },
        modifier = modifier.fillMaxWidth(),
        color = color,
        shape = MaterialTheme.shapes.extraLarge,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.Start,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.15f)
                    .cartoonCard(
                        color = MaterialTheme.colorScheme.surface,
                        shape = MaterialTheme.shapes.large,
                        shadowOffset = 0.dp,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(gameType.thumb),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().aspectRatio(1.15f),
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                stringResource(gameType.title),
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                stringResource(gameType.description),
                style = MaterialTheme.typography.bodyMedium,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .cartoonCard(
                        color = MaterialTheme.colorScheme.surface,
                        shape = CircleShape,
                        shadowOffset = 0.dp,
                        borderWidth = 2.dp,
                    )
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Text(stringResource(R.string.play), style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}


@Preview
@Composable
fun HomeScreenItemPreview() {
    SpinWheelTheme {
        HomeScreenItem(
            gameType = GameType(
                gameType = Game.Roulette,
                thumb = R.drawable.roulettee,
                title = R.string.roulette,
                description = R.string.roulette_description,
                onClick = {}
            ),
            color = cartoonPink,
            navigateToGame = {},
            modifier = Modifier.width(180.dp),
        )
    }
}
