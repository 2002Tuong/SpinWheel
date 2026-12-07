package com.example.touch.screen.result

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.layout.ContentScale
import com.example.designsystem.component.centeredMaxWidth
import android.app.Activity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.designsystem.component.SWButton
import com.example.designsystem.component.SWDeniedButton
import com.example.designsystem.component.SWIconButton
import com.example.designsystem.component.cartoonCard
import com.example.designsystem.theme.SpinWheelTheme
import com.example.touch.R
import com.example.ui.component.NavigationBackButtonWithNoEffect
import com.example.ui.component.NavigationTopBarTitle
import com.example.utils.share

@Composable
fun ResultScreenScreen(
    navigateBack: () -> Unit,
    navigateToHome: () -> Unit,
    tryAgain: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ResultScreenViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ResultScreenContent(
        uiState = uiState,
        navigateBack = navigateBack,
        navigateToHome = navigateToHome,
        tryAgain = tryAgain,
        modifier = modifier
    )
}

@Composable
private fun ResultScreenContent(
    uiState: ResultScreenViewModel.UiState,
    navigateBack: () -> Unit,
    navigateToHome: () -> Unit,
    tryAgain: () -> Unit,
    modifier: Modifier = Modifier
) {

    Column(
        modifier = modifier
            .fillMaxSize()
            .centeredMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        NavigationTopBarTitle(
            navigationButton = {
                NavigationBackButtonWithNoEffect(navigateBack)
            },
            titleContent = {
                Text(text = stringResource(R.string.result))
            },

            actionButton = {
                SWIconButton(
                    onClick = navigateToHome,
                    modifier = modifier,
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = MaterialTheme.colorScheme.tertiary
                    ),
                    content = {
                        Icon(
                            painter = painterResource(com.example.designsystem.R.drawable.home),
                            contentDescription = "",
                            modifier = Modifier.size(32.dp)
                        )
                    }
                )
            },
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        if (uiState.image != null) {
            Image(
                bitmap = uiState.image,
                contentDescription = null,
                // Shrinks to fit so the buttons below always stay on screen (landscape, small phones).
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .weight(1f, fill = false)
                    .padding(start = 20.dp, end = 24.dp, top = 20.dp)
                    .cartoonCard(
                        color = MaterialTheme.colorScheme.surface,
                        shape = MaterialTheme.shapes.extraLarge,
                    ),
            )
        } else {
            Spacer(modifier = Modifier.weight(1f))
        }

        val activity = LocalContext.current as Activity

        Row(
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 24.dp)
        ) {
            SWDeniedButton(
                onClick = tryAgain,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    stringResource(R.string.try_again),
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            Spacer(modifier = Modifier.weight(0.1f))

            SWButton(
                onClick = { uiState.uri?.let { activity.share(it) } },
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    stringResource(R.string.share),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}

@Preview
@Composable
private fun ResultScreenContentPreview() {
    SpinWheelTheme {
        ResultScreenContent(
            uiState = ResultScreenViewModel.UiState(),
            navigateBack = {},
            navigateToHome = { },
            tryAgain = {},
        )
    }
}