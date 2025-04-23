package com.example.home.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.designsystem.component.SWIconButton
import com.example.designsystem.theme.SpinWheelTheme
import com.example.home.R
import com.example.home.model.Game
import com.example.home.model.GameType

@Composable
internal fun HomeScreenItem(
    gameType: GameType,
    navigateToGame: (GameType) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.surface)
            .clickable(
                onClick = { navigateToGame(gameType) },
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            )
            .padding(start = 10.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        Column(
            modifier = Modifier.weight(.55f),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.Start
        ) {
            Text(stringResource(gameType.title), style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(10.dp))
            Text(stringResource(gameType.description),
                style = MaterialTheme.typography.bodyMedium,
                minLines = 2,)
            Spacer(modifier = Modifier.height(10.dp))

            SWIconButton(
                onClick = {},
                interactionSource = remember { MutableInteractionSource() }
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = ""
                )
            }
        }

        Image(
            painter = painterResource(gameType.thumb),
            contentDescription = null,
            modifier = Modifier.weight(.45f),
        )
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
            navigateToGame = {}
        )
    }
}