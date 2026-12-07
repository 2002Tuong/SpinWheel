package com.example.designsystem.component

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun SWTextFieldWithLabel(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: (@Composable () -> Unit)? = null,
    placeholder: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    isError: Boolean = false,
    colors: TextFieldColors = TextFieldDefaults.colors(
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
        disabledContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
        focusedTextColor = MaterialTheme.colorScheme.onSurface,
        errorPlaceholderColor = MaterialTheme.colorScheme.error,
        errorContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
        unfocusedIndicatorColor = MaterialTheme.colorScheme.outline,
        focusedIndicatorColor = MaterialTheme.colorScheme.primary,
        cursorColor = MaterialTheme.colorScheme.onSurface,
    )
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (label != null) {
            ProvideTextStyle(value = MaterialTheme.typography.bodyLarge) {
                label()
            }
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            isError = isError,
            singleLine = true,
            modifier = Modifier.animateContentSize().fillMaxWidth(),
            placeholder = placeholder,
            trailingIcon = trailingContent,
            colors = colors,
            shape = MaterialTheme.shapes.medium,
            textStyle = MaterialTheme.typography.bodyLarge,
        )
    }
}

@Preview
@Composable
private fun SWTextFieldWithLabelPreview() {
    SWTextFieldWithLabel(value = "", onValueChange = {},
        label = {Text("Name")},
        placeholder = { Text("Enter name roulette") },
        isError = false)
}

@Preview
@Composable
private fun SWTextFieldWithLabelErrorPreview() {
    SWTextFieldWithLabel(value = "", onValueChange = {},
        label = {Text("Name")},
        placeholder = { Text("Enter name roulette") },
        isError = true)
}

@Preview
@Composable
private fun SWTextFieldWithLabelHaveTextPreview() {
    SWTextFieldWithLabel(value = "123123", onValueChange = {},
        label = {Text("Name")},
        placeholder = { Text("Enter name roulette") },
        )
}