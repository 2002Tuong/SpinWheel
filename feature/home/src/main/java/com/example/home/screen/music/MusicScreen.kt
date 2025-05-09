package com.example.home.screen.music

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.designsystem.component.SWButton
import com.example.designsystem.theme.SpinWheelTheme
import com.example.home.R
import com.example.ui.component.NavigationBackButtonWithNoEffect
import com.example.ui.component.NavigationTopBarTitle
import com.example.ui.utils.clickableWithNoEffect
import com.example.utils.AudioPlayer

@Composable
fun MusicScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MusicViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    MusicContent(
        uiState = uiState,
        onBackClick = onBackClick,
        onSelectSong = viewModel::selectedSong,
        onSave = viewModel::save,
        modifier = modifier
    )
}

@Composable
private fun MusicContent(
    uiState: MusicViewModel.UiState,
    onBackClick: () -> Unit,
    onSelectSong: (AudioPlayer.Companion.AUDIO) -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        NavigationTopBarTitle(
            navigationButton = {
                NavigationBackButtonWithNoEffect(onClick = onBackClick)
            },
            titleContent = {
                Text(text = stringResource(R.string.music))
            },
            actionButton = {
                SWButton(
                    onClick = {
                        onSave()
                        onBackClick()
                    },
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.wrapContentSize(),
                ) {
                    Text(
                        text = stringResource(R.string.save),
                        modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Music items with radio buttons
        uiState.listSong.forEach {
            MusicItem(
                iconRes = R.drawable.ic_music,
                title = it.fileName,
                isSelected = it.fileName == uiState.selectSong,
                onClick = { onSelectSong(it) }
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun MusicItem(
    iconRes: Int,
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ListItem(
        leadingContent = { Icon(painterResource(iconRes), contentDescription = title) },
        headlineContent = { Text(title.removeSuffix(".mp3")) },
        trailingContent = {
            RadioButton(
                selected = isSelected,
                onClick = onClick
            )
        },
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .clickableWithNoEffect(onClick = onClick)
    )
}

@Preview
@Composable
private fun MusicContentPreview() {
    SpinWheelTheme {
        MusicContent(
            uiState = MusicViewModel.UiState(),
            onBackClick = {},
            onSelectSong = {},
            onSave = {}
        )
    }
}