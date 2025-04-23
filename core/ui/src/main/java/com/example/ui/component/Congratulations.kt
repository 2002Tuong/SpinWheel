package com.example.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieClipSpec
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.designsystem.theme.SpinWheelTheme
import com.example.ui.R

@Composable
fun CongratulationAnimation(
    isPlay: Boolean,
    modifier: Modifier = Modifier,
) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.congratulation))

    LottieAnimation(
        composition = composition,
        isPlaying = isPlay,
        iterations = LottieConstants.IterateForever,
        modifier = modifier,
    )
}

@Preview
@Composable
fun CongratulationAnimationPreview() {
    SpinWheelTheme {
        CongratulationAnimation(isPlay = true)
    }

}