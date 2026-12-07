package com.example.spinwheel.ui.splash

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.designsystem.component.cartoonBackground
import com.example.designsystem.component.cartoonCard
import com.example.designsystem.theme.SpinWheelTheme
import com.example.spinwheel.R

@Composable
fun SplashScreen(
    navigateToHomeScreen: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SplashViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(uiState.isComplete) {
        if(uiState.isComplete) {
            navigateToHomeScreen()
        }
    }
    SplashContent(
        modifier = modifier
    )
}

@Composable
fun SplashContent(
    modifier: Modifier = Modifier) {

    Box(
        modifier = modifier
            .fillMaxSize()
            .cartoonBackground(),
        contentAlignment = Alignment.Center
    ) {

        Image(
            painter = painterResource(R.drawable.app_icon),
            contentDescription = null,
            modifier = Modifier
                .size(120.dp)
                .cartoonCard(
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.extraLarge,
                    shadowOffset = 6.dp,
                )
        )

        LinearProgressIndicator(
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp)
        )
    }
}


@Preview
@Composable
fun SplashScreenPreview() {
    SpinWheelTheme {
        SplashContent(
        )
    }
}
