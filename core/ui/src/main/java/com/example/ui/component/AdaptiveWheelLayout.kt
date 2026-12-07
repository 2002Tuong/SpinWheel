package com.example.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.example.designsystem.component.isWideLayout

private val MaxWheelSize = 560.dp

/**
 * Places a wheel together with a header and controls, adapting to the space available:
 * - portrait phones: header, wheel, controls stacked; the wheel shrinks on short screens
 * - landscape phones / tablets / unfolded foldables: wheel on the left, header + controls on the right
 *
 * [wheel] receives a modifier that gives it its final square size.
 */
@Composable
fun AdaptiveWheelLayout(
    wheel: @Composable (Modifier) -> Unit,
    header: @Composable () -> Unit,
    controls: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        if (isWideLayout) {
            val wheelSize: Dp = min(min(maxHeight - 24.dp, maxWidth * 0.55f), MaxWheelSize)
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center,
                ) {
                    wheel(Modifier.size(wheelSize))
                }
                Column(
                    modifier = Modifier.weight(0.8f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    header()
                    Spacer(modifier = Modifier.height(24.dp))
                    controls()
                }
            }
        } else {
            // Leave ~40% of the height for header + controls so nothing is pushed off screen.
            val wheelSize: Dp = min(min(maxWidth - 24.dp, maxHeight * 0.6f), MaxWheelSize)
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(modifier = Modifier.height(8.dp))
                header()
                Spacer(modifier = Modifier.weight(1f, fill = false).height(28.dp))
                wheel(Modifier.size(wheelSize))
                Spacer(modifier = Modifier.weight(1f, fill = false).height(32.dp))
                controls()
            }
        }
    }
}
