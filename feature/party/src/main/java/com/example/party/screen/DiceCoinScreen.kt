package com.example.party.screen

import com.example.designsystem.component.isWideLayout
import com.example.designsystem.component.centeredMaxWidth
import com.example.designsystem.component.AdaptiveDefaults
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.designsystem.component.CartoonButton
import com.example.designsystem.component.CartoonIconButton
import com.example.designsystem.component.CartoonSurface
import com.example.designsystem.theme.SpinWheelTheme
import com.example.designsystem.theme.cartoonInk
import com.example.designsystem.theme.cartoonLavender
import com.example.designsystem.theme.cartoonMint
import com.example.designsystem.theme.cartoonSun
import com.example.designsystem.theme.cartoonSunLight
import com.example.party.R
import com.example.party.logic.CoinSide
import com.example.party.logic.flipCoin
import com.example.party.logic.rollDice
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.ui.component.NavigationBackButtonWithNoEffect
import com.example.ui.component.NavigationTopBarTitle

private const val MAX_DICE = 6

private enum class DiceCoinTab { Dice, Coin }

@Composable
fun DiceCoinScreen(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var tab by rememberSaveable { mutableStateOf(DiceCoinTab.Dice) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .centeredMaxWidth(AdaptiveDefaults.GridMaxWidth)
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        NavigationTopBarTitle(
            navigationButton = { NavigationBackButtonWithNoEffect(onClick = navigateBack) },
            titleContent = { Text(stringResource(R.string.dice_and_coin)) },
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TabPill(
                text = stringResource(R.string.dice),
                selected = tab == DiceCoinTab.Dice,
                onClick = { tab = DiceCoinTab.Dice },
            )
            TabPill(
                text = stringResource(R.string.coin),
                selected = tab == DiceCoinTab.Coin,
                onClick = { tab = DiceCoinTab.Coin },
            )
        }
        Spacer(modifier = Modifier.height(20.dp))

        Box(modifier = Modifier.weight(1f)) {
            when (tab) {
                DiceCoinTab.Dice -> DiceGame()
                DiceCoinTab.Coin -> CoinGame()
            }
        }
    }
}

@Composable
private fun TabPill(text: String, selected: Boolean, onClick: () -> Unit) {
    CartoonButton(
        onClick = onClick,
        color = if (selected) cartoonSun else MaterialTheme.colorScheme.surface,
        shape = CircleShape,
        modifier = Modifier.height(44.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 24.dp),
    ) {
        Text(text, style = MaterialTheme.typography.titleMedium)
    }
}

// ---------------------------------------------------------------------------------------------
// Dice
// ---------------------------------------------------------------------------------------------

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DiceGame() {
    var diceCount by rememberSaveable { mutableIntStateOf(2) }
    var values by rememberSaveable { mutableStateOf(arrayListOf(1, 1)) }
    var rolling by remember { mutableStateOf(false) }
    val shake = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    fun roll() {
        if (rolling) return
        rolling = true
        scope.launch {
            // Tumble through random faces, slowing down, then land on the real result.
            launch {
                shake.animateTo(1f, tween(650, easing = FastOutSlowInEasing))
                shake.snapTo(0f)
            }
            var pause = 40L
            repeat(8) {
                values = ArrayList(rollDice(diceCount))
                delay(pause)
                pause += 15
            }
            values = ArrayList(rollDice(diceCount))
            rolling = false
        }
    }

    val countStepper: @Composable () -> Unit = {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.number_of_dice), style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.width(16.dp))
            CartoonIconButton(
                onClick = {
                    diceCount--
                    values = ArrayList(values.take(diceCount))
                },
                enabled = diceCount > 1 && !rolling,
                size = 40.dp,
            ) { Text("-", style = MaterialTheme.typography.titleLarge) }
            Text(
                diceCount.toString(),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(horizontal = 14.dp),
            )
            CartoonIconButton(
                onClick = {
                    diceCount++
                    values = ArrayList(values + 1)
                },
                enabled = diceCount < MAX_DICE && !rolling,
                size = 40.dp,
            ) { Text("+", style = MaterialTheme.typography.titleLarge) }
        }
    }
    val totalAndRoll: @Composable () -> Unit = {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (values.size > 1) {
                Text(
                    stringResource(R.string.dice_total, values.sum()),
                    style = MaterialTheme.typography.headlineSmall,
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
            BigActionButton(
                text = stringResource(R.string.roll),
                onClick = ::roll,
                enabled = !rolling,
                color = cartoonMint,
            )
        }
    }
    val diceArea: @Composable (Modifier) -> Unit = { areaModifier ->
        BoxWithConstraints(modifier = areaModifier, contentAlignment = Alignment.Center) {
            // Fit up to 3 dice per row inside whatever space is left.
            val perRow = minOf(values.size, 3).coerceAtLeast(1)
            val rows = (values.size + 2) / 3
            val spacing = 18.dp
            val fitWidth = (maxWidth - spacing * (perRow - 1)) / perRow
            val fitHeight = (maxHeight - spacing * (rows - 1)) / rows.coerceAtLeast(1)
            val dieSize = minOf(minOf(fitWidth, fitHeight) * 0.9f, if (values.size <= 2) 130.dp else 100.dp)
                .coerceAtLeast(40.dp)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(spacing, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(spacing),
                maxItemsInEachRow = 3,
            ) {
                values.forEachIndexed { index, value ->
                    // Each die wobbles in a slightly different direction while rolling.
                    val direction = if (index % 2 == 0) 1f else -1f
                    DieFace(
                        value = value,
                        size = dieSize,
                        modifier = Modifier.graphicsLayer {
                            rotationZ = shake.value * 360f * direction
                            val scale = 1f - 0.15f * kotlin.math.sin(shake.value * Math.PI).toFloat()
                            scaleX = scale
                            scaleY = scale
                        },
                    )
                }
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        if (isWideLayout) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                diceArea(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(16.dp)
                )
                Column(
                    modifier = Modifier.weight(0.8f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    countStepper()
                    totalAndRoll()
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                countStepper()
                diceArea(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(vertical = 16.dp)
                )
                totalAndRoll()
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun BigActionButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean,
    color: androidx.compose.ui.graphics.Color,
) {
    CartoonButton(
        onClick = onClick,
        enabled = enabled,
        color = color,
        shape = CircleShape,
        modifier = Modifier
            .widthIn(min = 200.dp, max = 320.dp)
            .height(64.dp),
    ) {
        Text(text.uppercase() + "!", style = MaterialTheme.typography.headlineSmall)
    }
}

/** Pip positions on a 3x3 grid (0..2, 0..2) for each face. */
private val PIPS: Map<Int, List<Pair<Int, Int>>> = mapOf(
    1 to listOf(1 to 1),
    2 to listOf(0 to 0, 2 to 2),
    3 to listOf(0 to 0, 1 to 1, 2 to 2),
    4 to listOf(0 to 0, 2 to 0, 0 to 2, 2 to 2),
    5 to listOf(0 to 0, 2 to 0, 1 to 1, 0 to 2, 2 to 2),
    6 to listOf(0 to 0, 0 to 1, 0 to 2, 2 to 0, 2 to 1, 2 to 2),
)

@Composable
private fun DieFace(value: Int, size: Dp, modifier: Modifier = Modifier) {
    CartoonSurface(
        onClick = null,
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        modifier = modifier.size(size),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    val cell = this.size.width / 4f
                    val radius = this.size.width * 0.09f
                    PIPS[value].orEmpty().forEach { (col, row) ->
                        drawCircle(
                            color = cartoonInk,
                            radius = radius,
                            center = Offset(cell * (col + 1), cell * (row + 1)),
                        )
                    }
                }
        )
    }
}

// ---------------------------------------------------------------------------------------------
// Coin
// ---------------------------------------------------------------------------------------------

@Composable
private fun CoinGame() {
    var side by rememberSaveable { mutableStateOf<CoinSide?>(null) }
    var heads by rememberSaveable { mutableIntStateOf(0) }
    var tails by rememberSaveable { mutableIntStateOf(0) }
    var flipping by remember { mutableStateOf(false) }
    val rotation = remember { Animatable(0f) }
    val lift = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    fun flip() {
        if (flipping) return
        flipping = true
        val result = flipCoin()
        scope.launch {
            // Several full turns; ends on 0 deg for heads and 180 deg for tails.
            val start = rotation.value % 360f
            rotation.snapTo(start)
            val target = start - start % 360f + 360f * 6 + if (result == CoinSide.Heads) 0f else 180f
            launch {
                lift.animateTo(1f, tween(450))
                lift.animateTo(0f, tween(450))
            }
            rotation.animateTo(target, tween(900, easing = FastOutSlowInEasing))
            side = result
            if (result == CoinSide.Heads) heads++ else tails++
            flipping = false
        }
    }

    // While animating, the visible face depends on the current angle.
    val angle = ((rotation.value % 360f) + 360f) % 360f
    val showingTails = if (flipping || side == null) angle in 90f..270f else side == CoinSide.Tails

    val coin: @Composable (Dp) -> Unit = { coinSize ->
        CartoonSurface(
            onClick = ::flip,
            color = if (showingTails) cartoonLavender else cartoonSun,
            shape = CircleShape,
            shadowOffset = 6.dp,
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(coinSize)
                .graphicsLayer {
                    rotationX = rotation.value
                    translationY = -lift.value * coinSize.toPx() * 0.5f
                    cameraDistance = 16f * density
                },
        ) {
            Box(
                modifier = Modifier
                    .size(coinSize * 0.75f)
                    .drawBehind {
                        drawCircle(cartoonSunLight.copy(alpha = 0.6f))
                        drawCircle(
                            cartoonInk,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(3.dp.toPx())
                        )
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    if (showingTails) stringResource(R.string.tails_short) else stringResource(R.string.heads_short),
                    style = MaterialTheme.typography.headlineLarge,
                    // Counter-rotate so the letter is never drawn mirrored on the back face.
                    modifier = Modifier.graphicsLayer {
                        rotationX = if (showingTails) 180f else 0f
                    },
                )
            }
        }
    }
    val resultAndFlip: @Composable () -> Unit = {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                when (side) {
                    CoinSide.Heads -> stringResource(R.string.heads)
                    CoinSide.Tails -> stringResource(R.string.tails)
                    null -> stringResource(R.string.tap_to_flip)
                },
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                stringResource(R.string.coin_score, heads, tails),
                style = MaterialTheme.typography.bodyLarge,
            )
            Spacer(modifier = Modifier.height(16.dp))
            BigActionButton(
                text = stringResource(R.string.flip),
                onClick = ::flip,
                enabled = !flipping,
                color = cartoonSun,
            )
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        if (isWideLayout) {
            // The coin jumps up by half its size, so keep headroom for it.
            val coinSize = minOf(maxHeight * 0.55f, maxWidth * 0.35f, 220.dp)
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center,
                ) { coin(coinSize) }
                Box(
                    modifier = Modifier.weight(0.8f),
                    contentAlignment = Alignment.Center,
                ) { resultAndFlip() }
            }
        } else {
            val coinSize = minOf(maxHeight * 0.35f, maxWidth * 0.6f, 240.dp)
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) { coin(coinSize) }
                resultAndFlip()
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Preview
@Composable
private fun DiceCoinPreview() {
    SpinWheelTheme {
        DiceCoinScreen(navigateBack = {})
    }
}
