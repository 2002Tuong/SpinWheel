package com.example.party.screen

import com.example.designsystem.component.isWideLayout
import com.example.designsystem.component.centeredMaxWidth
import com.example.designsystem.component.AdaptiveDefaults
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.designsystem.component.CartoonButton
import com.example.designsystem.component.CartoonSurface
import com.example.designsystem.theme.SpinWheelTheme
import com.example.designsystem.theme.cartoonLavender
import com.example.designsystem.theme.cartoonPeach
import com.example.designsystem.theme.cartoonSky
import com.example.party.R
import com.example.party.logic.TruthOrDareDeck
import com.example.party.logic.TruthOrDareKind
import com.example.ui.component.NavigationBackButtonWithNoEffect
import com.example.ui.component.NavigationTopBarTitle

@Composable
fun TruthOrDareScreen(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val deck = remember { TruthOrDareDeck() }
    var kind by rememberSaveable { mutableStateOf<TruthOrDareKind?>(null) }
    var question by rememberSaveable { mutableStateOf<String?>(null) }
    // Bumped on every draw so the card flips even if the same kind is chosen twice in a row.
    var drawCount by rememberSaveable { mutableIntStateOf(0) }

    TruthOrDareContent(
        kind = kind,
        question = question,
        drawCount = drawCount,
        onPick = { picked ->
            kind = picked
            question = deck.draw(picked)
            drawCount++
        },
        navigateBack = navigateBack,
        modifier = modifier,
    )
}

@Composable
private fun TruthOrDareContent(
    kind: TruthOrDareKind?,
    question: String?,
    drawCount: Int,
    onPick: (TruthOrDareKind) -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .centeredMaxWidth(AdaptiveDefaults.GridMaxWidth)
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        NavigationTopBarTitle(
            navigationButton = { NavigationBackButtonWithNoEffect(onClick = navigateBack) },
            titleContent = { Text(stringResource(R.string.truth_or_dare)) },
        )

        BoxWithConstraints(modifier = Modifier.weight(1f)) {
            if (isWideLayout) {
                // Landscape / tablet: card on the left, hint + buttons on the right.
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    QuestionCard(
                        kind = kind,
                        question = question,
                        drawCount = drawCount,
                        modifier = Modifier
                            .weight(1.4f)
                            .fillMaxHeight()
                            .padding(top = 8.dp, end = 4.dp)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Hint()
                        PickButton(TruthOrDareKind.Truth, onPick, Modifier.fillMaxWidth())
                        PickButton(TruthOrDareKind.Dare, onPick, Modifier.fillMaxWidth())
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .centeredMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Hint()
                    Spacer(modifier = Modifier.height(24.dp))
                    QuestionCard(
                        kind = kind,
                        question = question,
                        drawCount = drawCount,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(end = 4.dp)
                    )
                    Spacer(modifier = Modifier.height(28.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp, end = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        PickButton(TruthOrDareKind.Truth, onPick, Modifier.weight(1f))
                        PickButton(TruthOrDareKind.Dare, onPick, Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun Hint() {
    Text(
        stringResource(R.string.truth_or_dare_hint),
        style = MaterialTheme.typography.bodyLarge,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun PickButton(
    kind: TruthOrDareKind,
    onPick: (TruthOrDareKind) -> Unit,
    modifier: Modifier = Modifier,
) {
    CartoonButton(
        onClick = { onPick(kind) },
        color = if (kind == TruthOrDareKind.Truth) cartoonSky else cartoonPeach,
        modifier = modifier.height(64.dp),
    ) {
        Text(
            stringResource(if (kind == TruthOrDareKind.Truth) R.string.truth else R.string.dare),
            style = MaterialTheme.typography.headlineSmall,
        )
    }
}

@Composable
private fun QuestionCard(
    kind: TruthOrDareKind?,
    question: String?,
    drawCount: Int,
    modifier: Modifier = Modifier,
) {
    // Card flip: rotate to 90 deg (edge-on), content swaps, rotate back to 0.
    val rotation = remember { Animatable(0f) }
    var shownKind by remember { mutableStateOf(kind) }
    var shownQuestion by remember { mutableStateOf(question) }
    LaunchedEffect(drawCount) {
        if (drawCount == 0 || (shownQuestion == question && shownKind == kind)) {
            shownKind = kind
            shownQuestion = question
            return@LaunchedEffect
        }
        rotation.animateTo(90f, tween(160))
        shownKind = kind
        shownQuestion = question
        rotation.snapTo(-90f)
        rotation.animateTo(0f, tween(220))
    }

    val color = when (shownKind) {
        TruthOrDareKind.Truth -> cartoonSky
        TruthOrDareKind.Dare -> cartoonPeach
        null -> cartoonLavender
    }

    CartoonSurface(
        onClick = null,
        color = color,
        shape = MaterialTheme.shapes.extraLarge,
        shadowOffset = 6.dp,
        contentAlignment = Alignment.Center,
        modifier = modifier.graphicsLayer {
            rotationY = rotation.value
            cameraDistance = 12f * density
        },
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                when (shownKind) {
                    TruthOrDareKind.Truth -> stringResource(R.string.truth)
                    TruthOrDareKind.Dare -> stringResource(R.string.dare)
                    null -> "?"
                }.uppercase(),
                style = MaterialTheme.typography.headlineLarge,
            )
            Spacer(modifier = Modifier.height(20.dp))
            Box(contentAlignment = Alignment.Center) {
                Text(
                    shownQuestion ?: stringResource(R.string.truth_or_dare_empty),
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Preview
@Composable
private fun TruthOrDarePreview() {
    SpinWheelTheme {
        TruthOrDareContent(
            kind = TruthOrDareKind.Dare,
            question = "Do 10 push-ups.",
            drawCount = 1,
            onPick = {},
            navigateBack = {},
        )
    }
}
