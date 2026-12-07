package com.example.roulette.screen.dashboard

import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import com.example.designsystem.component.centeredMaxWidth
import com.example.designsystem.component.AdaptiveDefaults
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import com.example.designsystem.component.CartoonButton
import com.example.designsystem.component.CartoonIconButton
import com.example.designsystem.component.CartoonSurface
import com.example.designsystem.theme.cartoonCardColors
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.designsystem.component.SWDeniedButton
import com.example.designsystem.component.SWIconButton
import com.example.designsystem.component.SWOutlinedButton
import com.example.model.Roulette
import com.example.roulette.R
import com.example.roulette.component.MenuOption
import com.example.ui.component.NavigationBackButtonWithNoEffect
import com.example.ui.component.NavigationTopBarTitle
import com.example.ui.component.SpinWheel
import com.example.ui.component.rememberSpinWheelState

@Composable
fun ListRouletteScreen(
    navigateToSpinRoulette: (Int) -> Unit,
    navigateToAddRoulette: () -> Unit,
    navigateToEditRoulette: (Int) -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val roulettes by viewModel.roulettes.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ListRouletteContent(
        roulettes = roulettes,
        uiState = uiState,
        navigateToSpinRoulette = navigateToSpinRoulette,
        navigateToAddRoulette = navigateToAddRoulette,
        navigateBack = navigateBack,
        navigateToEditRoulette = navigateToEditRoulette,
        openMenu = viewModel::openMenu,
        closeMenu = viewModel::closeMenu,
        selectItem = viewModel::selectItem,
        removeItem = viewModel::deleteItem,
        modifier = modifier
    )
}

@Composable
private fun ListRouletteContent(
    roulettes: List<Roulette> = emptyList(),
    uiState: DashboardViewModel.UiState,
    openMenu: () -> Unit,
    closeMenu: () -> Unit,
    selectItem:(Int) -> Unit,
    removeItem: () -> Unit,
    navigateToSpinRoulette: (Int) -> Unit,
    navigateToAddRoulette: () -> Unit,
    navigateToEditRoulette: (Int) -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .centeredMaxWidth(AdaptiveDefaults.GridMaxWidth)
            .padding(horizontal = 13.dp)
    ) {
        NavigationTopBarTitle(
            navigationButton = {
                NavigationBackButtonWithNoEffect(onClick = navigateBack)
            },
            titleContent = {
                Text(stringResource(R.string.roulette))
            }
        )

        if(roulettes.isEmpty()) {
            EmptyListRoulette(
                modifier = Modifier.weight(1f)
            )
        } else {
            Spacer(modifier = Modifier.height(24.dp))
            var offset by remember { mutableStateOf(IntOffset.Zero) }
            // One column on phones, two or more side by side on wide screens.
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 340.dp),
                modifier = Modifier
                    .weight(1f)
                    .padding(bottom = 8.dp),
                contentPadding = PaddingValues(end = 6.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                itemsIndexed(roulettes, key = { _, item -> item.id }) { index, it ->
                    RouletteItem(
                        roulette = it,
                        color = cartoonCardColors[index % cartoonCardColors.size],
                        setPosition = {offset = it},
                        openMenu = {
                            selectItem(it.id)
                            openMenu() },
                        navigateToEditRoulette = navigateToEditRoulette,
                        navigateToSpinRoulette = navigateToSpinRoulette)
                }
            }
            if(uiState.showMenuDialog) {
                MenuOption(
                    removeSpinWheel = removeItem,
                    onClose = closeMenu,
                    offSet = offset.copy(y = offset.y + 130)
                )
            }
        }

        SWOutlinedButton(
            onClick = navigateToAddRoulette,
            modifier = Modifier
                .centeredMaxWidth()
                .padding(bottom = 10.dp, end = 4.dp)) {
            Text(stringResource(R.string.add_roulette))
        }
    }
}

@Composable
private fun EmptyListRoulette(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = stringResource(R.string.no_roulette_here),
            style = MaterialTheme.typography.bodyMedium)
        Text(text = stringResource(R.string.add_your_new_roulette_now),
            style = MaterialTheme.typography.bodyMedium)
    }
}


@Composable
private fun RouletteItem(
    roulette: Roulette,
    color: Color,
    setPosition: (IntOffset) -> Unit,
    openMenu: () -> Unit,
    navigateToSpinRoulette: (Int) -> Unit,
    navigateToEditRoulette: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var offset by remember { mutableStateOf(IntOffset.Zero) }
    CartoonSurface(
        onClick = { navigateToSpinRoulette(roulette.id) },
        modifier = modifier.fillMaxWidth(),
        color = color,
        shape = MaterialTheme.shapes.extraLarge,
    ) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, top = 14.dp, bottom = 14.dp, end = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = roulette.name,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = pluralStringResource(R.plurals.option_count, roulette.options.size, roulette.options.size),
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                CartoonButton(
                    onClick = { navigateToEditRoulette(roulette.id) },
                    color = MaterialTheme.colorScheme.surface,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    modifier = Modifier.height(40.dp),
                ) {
                    Text(text = stringResource(R.string.edit), style = MaterialTheme.typography.titleSmall)
                }

                Spacer(modifier = Modifier.width(12.dp))
                CartoonIconButton(
                    onClick = {
                        setPosition(offset)
                        openMenu() },
                    size = 40.dp,
                    modifier = Modifier.onGloballyPositioned {
                        val position = it.positionInWindow()
                        offset = IntOffset(position.x.toInt(), position.y.toInt())
                    }
                ) {
                    Icon(painterResource(R.drawable.more_horiz),
                        contentDescription = null)
                }
            }
        }
        Spacer(modifier = Modifier.width(10.dp))
        val spinWheelState = rememberSpinWheelState(roulette.options.sumOf { it.quantity })
        SpinWheel(
            spinWheelState,
            roulette = roulette,
            modifier = Modifier.weight(1f)
        )
    }
    }
}