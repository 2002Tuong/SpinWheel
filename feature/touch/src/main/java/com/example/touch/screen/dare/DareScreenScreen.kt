package com.example.touch.screen.dare

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.designsystem.theme.SpinWheelTheme
import com.example.model.Dare
import com.example.touch.R
import com.example.touch.screen.dare.component.ItemDare
import com.example.ui.component.NavigationBackButtonWithNoEffect
import com.example.ui.component.NavigationTopBarTitle
import com.example.ui.utils.clickableWithNoEffect

@Composable
fun DareScreenScreen(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DareScreenViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    LaunchedEffect(uiState.error) {
        if (uiState.error.isNotEmpty()) {
            Toast.makeText(context, uiState.error, Toast.LENGTH_SHORT).show()
            viewModel.resetErrorMessage()
        }
    }

    DareScreenContent(
        uiState = uiState,
        navigateBack = navigateBack,
        onFlip = viewModel::flip,
        modifier = modifier,
    )
}

@Composable
private fun DareScreenContent(
    uiState: DareScreenViewModel.UiState,
    modifier: Modifier = Modifier,
    onFlip: (index: Int) -> Unit,
    navigateBack: () -> Unit
) {
    Column(
        modifier = modifier
    ) {
        NavigationTopBarTitle(
            navigationButton = {
                NavigationBackButtonWithNoEffect(navigateBack)
            },
            titleContent = {
                Text(text = stringResource(R.string.result))
            },

            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
        )
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 104.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            contentPadding = PaddingValues(16.dp)
        ) {
            itemsIndexed(
                items = uiState.question,
                key = { _, item -> item.question }) { index: Int, item: Dare ->
                ItemDare(
                    dare = item,
                    isFlipped = uiState.isFlipped[index],
                    modifier = Modifier
                        .aspectRatio(1f)
                        .clickableWithNoEffect(onClick = { onFlip(index) })
                )
            }
        }
    }
}

@Preview
@Composable
private fun DareScreenContentPreview() {
    SpinWheelTheme {
        DareScreenContent(
            uiState = DareScreenViewModel.UiState(),
            navigateBack = {},
            onFlip = {}
        )
    }
}