package com.example.roulette.screen.edit

import com.example.designsystem.component.centeredMaxWidth
import com.example.utils.chooseTextColor
import com.example.designsystem.theme.cartoonInk
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import android.widget.Toast
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.designsystem.component.SWButton
import com.example.designsystem.component.SWConfirmDialog
import com.example.designsystem.component.SWDeniedButton
import com.example.designsystem.component.SWSelectQuantityDropDown
import com.example.designsystem.component.SWTextButton
import com.example.designsystem.component.SWTextFieldWithLabel
import com.example.designsystem.theme.SpinWheelTheme
import com.example.designsystem.theme.pickerColor
import com.example.model.Option
import com.example.roulette.R
import com.example.ui.component.NavigationBackButtonWithNoEffect
import com.example.ui.component.NavigationTopBarTitle
import com.example.ui.utils.clickableWithNoEffect
import com.example.utils.toAARRGGBBLong

@Composable
fun EditRouletteScreen(
    navigateBack: () -> Unit,
    navigateToPreview: () -> Unit,
    navigateToSpin: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EditRouletteViewModel = hiltViewModel()
) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    LaunchedEffect(uiState.quantityErrorMessage) {
        if(uiState.quantityErrorMessage != null) {
            Toast.makeText(context, uiState.quantityErrorMessage, Toast.LENGTH_SHORT).show()
            viewModel.resetErrorMessage()
        }

    }
    EditRouletteContent(
        uiState = uiState,
        navigateBack = navigateBack,
        changeName = viewModel::changeName,
        addOption = viewModel::addOption,
        editOption = viewModel::editOption,
        editQuantity = viewModel::editQuantity,
        removeOption = viewModel::removeOption,
        openAddDialog = viewModel::openAddDialog,
        closeAddDialog = viewModel::closeAddDialog,
        openConfirmDialog = viewModel::openConfirmDeleteDialog,
        closeConfirmDialog = viewModel::closeConfirmDeleteDialog,
        onPreview = {
            viewModel.preview {
                navigateToPreview()
            }
        },
        onSaveAndSpin = {
            viewModel.saveAndSpin {
                navigateToSpin(it)
            }
        },
        modifier = modifier
    )
}

@Composable
fun EditRouletteContent(
    uiState: EditRouletteViewModel.UiState,
    navigateBack: () -> Unit,
    changeName: (String) -> Unit,
    addOption: (String, Long) -> Unit,
    editOption: (Int, String) -> Unit,
    editQuantity: (Int, Int) -> Unit,
    removeOption: (Int) -> Unit,
    openAddDialog: () -> Unit ,
    closeAddDialog: () -> Unit,
    openConfirmDialog: () -> Unit,
    closeConfirmDialog: () -> Unit,
    onPreview: () -> Unit,
    onSaveAndSpin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    var selectOptionIndex by remember { mutableIntStateOf(-1) }
    Column(
        modifier = modifier
            .fillMaxSize()
            .centeredMaxWidth()
            .padding(horizontal = 12.dp)
            .clickable(
                onClick = { focusManager.clearFocus() },
                indication = null,
                interactionSource = remember { MutableInteractionSource() })
            .verticalScroll(rememberScrollState()),
    ) {

        NavigationTopBarTitle(
            navigationButton = {
                NavigationBackButtonWithNoEffect(onClick = navigateBack)
            },
            titleContent = {
                Text(stringResource(if(uiState.isEditing) R.string.edit_roulette else R.string.add_roulette))
            }
        )

        Spacer(modifier = Modifier.height(40.dp))
        SWTextFieldWithLabel(
            value = uiState.rouletteName,
            onValueChange = changeName,
            label = { Text(stringResource(R.string.name), style = MaterialTheme.typography.bodyLarge) },
            placeholder = { Text(stringResource(R.string.enter_name_roulette), style = MaterialTheme.typography.bodyMedium) },
            isError = uiState.isNameError,
            modifier = Modifier.fillMaxWidth()
            )

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider(modifier = Modifier.fillMaxWidth(), thickness = 2.dp, color = cartoonInk.copy(alpha = 0.15f))
        Spacer(modifier = Modifier.height(16.dp))
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.weight(1f)
        ) {
            itemsIndexed(uiState.options) { index, item ->
                SWTextFieldWithLabel(
                    value = item.option,
                    isError = uiState.isOptionError[index],
                    onValueChange = {value -> editOption(index, value) },
                    placeholder = { Text(stringResource(R.string.enter_option), style = MaterialTheme.typography.bodyMedium) },
                    label = {Text(stringResource(R.string.option, index + 1), style = MaterialTheme.typography.bodyLarge)},
                    trailingContent = {
                        Row {
                            SWSelectQuantityDropDown(
                                quantity = item.quantity,
                                onSelected = {quantity -> editQuantity(index, quantity)}
                            )
                            Spacer(modifier = Modifier.width(12.dp))

                            val enableDelete = uiState.options.size > 1
                            Icon(
                                painter = painterResource(R.drawable.icon_delete),
                                contentDescription = null,
                                modifier = Modifier.clickableWithNoEffect(
                                    onClick = {
                                        selectOptionIndex = index
                                        openConfirmDialog()
                                    },
                                    enabled = enableDelete
                                ),
                                tint = if(enableDelete) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                            )
                        }
                    }
                )
            }
            item{
                SWTextButton(onClick = openAddDialog) {
                    Text(stringResource(R.string.add_option),
                        style = MaterialTheme.typography.titleMedium)
                }
            }
        }

        Spacer(modifier = modifier.height(16.dp))
        Row(
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 14.dp)
        ) {
            SWDeniedButton(
                onClick = onPreview,
                modifier = Modifier.weight(1f)
            ) {
                Text(stringResource(R.string.preview))
            }

            Spacer(modifier = Modifier.weight(0.1f))

            SWButton(
                onClick = onSaveAndSpin,
                modifier = Modifier.weight(1f)
            ) {
                Text(stringResource(R.string.save_and_spin))
            }
        }
    }



    if(uiState.isAddOptionDialogOpen) {
        var pickOption by remember { mutableStateOf("") }
        var pickColor by remember { mutableLongStateOf(0L) }
        SWConfirmDialog(
            onDismissRequest = closeAddDialog,
            onOkClick = {
                addOption(pickOption, pickColor)
                closeAddDialog()
                        },
            onCancelClick = closeAddDialog,
            messageContent = {
                SWTextFieldWithLabel(
                    value = pickOption,
                    onValueChange = {pickOption = it},
                    label = { Text(stringResource(R.string.name), style = MaterialTheme.typography.bodyLarge) },
                    placeholder = { Text(stringResource(R.string.enter_option), style = MaterialTheme.typography.bodyMedium) },
                    )

                Spacer(modifier = Modifier.height(12.dp))
                Text(stringResource(R.string.color),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.align(Alignment.Start))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 10.dp)
                ) {
                    items(pickerColor) { color ->
                        val selected = pickColor == color.toAARRGGBBLong()
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (selected) 3.dp else 2.dp,
                                    color = cartoonInk,
                                    shape = CircleShape
                                )
                                .clickableWithNoEffect(onClick = { pickColor = color.toAARRGGBBLong() }),
                            contentAlignment = Alignment.Center
                        ) {
                            if(selected) {
                                Icon(
                                    painter = painterResource(R.drawable.icon_check),
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                    tint = chooseTextColor(color)
                                )
                            }
                        }

                    }
                }
            },
            modifier = Modifier.padding(horizontal = 14.dp)
        )
    }

    if(uiState.isDeleteDialogOpen) {
        SWConfirmDialog(
            onDismissRequest = closeConfirmDialog,
            onOkClick = {
                if(selectOptionIndex > -1) removeOption(selectOptionIndex)
                closeConfirmDialog()
                        },
            onCancelClick = closeConfirmDialog,
            messageContent = {
                Text(stringResource(R.string.remove, "?"),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(bottom = 6.dp))
                Text(stringResource(R.string.remove_confirm),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = 10.dp))

            },
            confirmText = {
                Text(stringResource(R.string.remove, ""),
                    style = MaterialTheme.typography.bodySmall)
            }
        )
    }
}

@Preview
@Composable
fun EditRouletteContentPreview() {
    SpinWheelTheme {
        EditRouletteContent(
            uiState = EditRouletteViewModel.UiState(
                rouletteName = "test",
                options = listOf(
                    Option(option = "", color = 0xFFABCA00)
                )
            ),
            navigateBack = {},
            onPreview = {},
            onSaveAndSpin = {},
            changeName = {},
            editOption = { _, _ -> },
            editQuantity = { _, _ -> },
            removeOption = {},
            addOption = {_,_ ->},
            openAddDialog = {  },
            closeAddDialog = {  },
            openConfirmDialog = {},
            closeConfirmDialog = {},
        )
    }
}