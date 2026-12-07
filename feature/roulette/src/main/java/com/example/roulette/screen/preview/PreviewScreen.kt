 package com.example.roulette.screen.preview

 import androidx.compose.foundation.layout.widthIn
import com.example.ui.component.AdaptiveWheelLayout
import androidx.compose.foundation.layout.Arrangement
 import androidx.compose.foundation.layout.Column
 import androidx.compose.foundation.layout.Row
 import androidx.compose.foundation.layout.Spacer
 import androidx.compose.foundation.layout.aspectRatio
 import androidx.compose.foundation.layout.fillMaxSize
 import androidx.compose.foundation.layout.fillMaxWidth
 import androidx.compose.foundation.layout.height
 import androidx.compose.foundation.layout.padding
 import androidx.compose.foundation.layout.size
 import androidx.compose.material3.MaterialTheme
 import androidx.compose.material3.ProvideTextStyle
 import androidx.compose.material3.Text
 import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
 import androidx.compose.ui.Alignment
 import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.Modifier
 import androidx.compose.ui.res.stringResource
 import androidx.compose.ui.unit.dp
 import androidx.lifecycle.compose.collectAsStateWithLifecycle
 import androidx.hilt.navigation.compose.hiltViewModel
 import com.example.designsystem.component.SWButton
 import com.example.designsystem.component.SWDeniedButton
 import com.example.designsystem.theme.SpinWheelTheme
 import com.example.model.Roulette
 import com.example.roulette.R
 import com.example.ui.component.NavigationBackButtonWithNoEffect
 import com.example.ui.component.NavigationTopBarTitle
 import com.example.ui.component.SpinWheel
 import com.example.ui.component.rememberSpinWheelState

 @Composable
fun PreviewScreen(
     navigateBack: () -> Unit,
     navigateToSpin: (Int) -> Unit,
     modifier: Modifier = Modifier,
     viewModel: PreviewViewModel = hiltViewModel()
) {
    val roulette by viewModel.roulette.collectAsStateWithLifecycle()
     PreviewContent(
         roulette = roulette!!,
         onNavigationBack = navigateBack,
         onSaveRoulette = { viewModel.saveRoulette(navigateToSpin) },
         modifier = modifier
    )
}

@Composable
private fun PreviewContent(
    roulette: Roulette,
    onNavigationBack: () -> Unit,
    onSaveRoulette: () -> Unit,
    modifier: Modifier = Modifier
) {

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp),
        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
    ) {
        NavigationTopBarTitle(
            navigationButton = { NavigationBackButtonWithNoEffect(
                onNavigationBack
            ) }
        ) {
            Text(stringResource(R.string.preview))
        }

        val spinWheelState = rememberSpinWheelState(roulette.options.sumOf { it.quantity })
        AdaptiveWheelLayout(
            modifier = Modifier.weight(1f),
            header = {
                Text(roulette.name, style = MaterialTheme.typography.titleLarge)
            },
            wheel = { wheelModifier -> SpinWheel(spinWheelState, roulette, modifier = wheelModifier) },
            controls = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .widthIn(max = 480.dp)
                        .padding(bottom = 16.dp, end = 4.dp)
                ) {
                    SWDeniedButton(
                        onClick = onNavigationBack,
                        modifier = Modifier.weight(0.8f)
                    ) {
                        Text(stringResource(R.string.edit))
                    }
                    SWButton(
                        onClick = onSaveRoulette,
                        modifier = Modifier.weight(0.8f)
                    ) {
                        Text(stringResource(R.string.save_and_spin))
                    }
                }
            },
        )
    }
}

@Preview
@Composable
private fun PreviewContentPreview() {
    SpinWheelTheme {
//        PreviewContent(
//            roulette = ,
//            onNavigationBack = {}
//        )
    }
}