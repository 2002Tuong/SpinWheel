package com.example.designsystem.component

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.designsystem.theme.SpinWheelTheme


@Composable
fun SWButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: androidx.compose.ui.graphics.Shape = MaterialTheme.shapes.medium,
    content: @Composable () -> Unit
) {
    CartoonButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        shape = shape,
        content = content,
    )
}

@Composable
fun SWDeniedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    CartoonButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        content = content,
    )
}

@Composable
fun SWOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    CartoonButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        content = content,
    )
}

@Composable
fun SWTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    TextButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurface)
    ) {
        ProvideTextStyle(MaterialTheme.typography.titleSmall) { content() }
    }
}

@Composable
fun SWIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    colors: IconButtonColors = IconButtonDefaults.iconButtonColors(
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ),
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    CartoonIconButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        color = colors.containerColor,
        contentColor = colors.contentColor,
        content = content,
    )
}

@Composable
fun SWTransparentIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit
    ) {
    IconButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        content = content
    )
}

@Preview
@Composable
private fun SWButtonPreview() {
    SpinWheelTheme {
        SWButton(onClick = {}) {
            Text("Share")
        }
    }
}

@Preview
@Composable
private fun SWDeniedButtonPreview() {
    SpinWheelTheme {
        SWDeniedButton(onClick = {}) {
            Text("Try Again")
        }

    }
}

@Preview
@Composable
private fun SWOutlinedButtonPreview() {
    SpinWheelTheme {
        SWOutlinedButton(
            onClick = {},
            modifier = Modifier.fillMaxWidth()) {
            Text("Add Roulette")
        }
    }
}

@Preview
@Composable
fun SWTextButtonPreview() {
    SpinWheelTheme { 
        SWTextButton(onClick = {}) {
            Text("+ Add Option")
        }
    }
}

@Preview
@Composable
private fun SWTransparentIconButtonPreview() {
    SpinWheelTheme {
        SWTransparentIconButton(
            onClick = {}) {
            Icon(
                imageVector = Icons.Default.ArrowForward,
                contentDescription = ""
            )
        }
    }
}

@Preview
@Composable
private fun SWIconButtonPreview() {
    SpinWheelTheme {
        SWIconButton(
            onClick = {},
            colors = IconButtonDefaults.iconButtonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        ) {
            Icon(
                imageVector = Icons.Default.ArrowForward,
                contentDescription = ""
            )
        }
    }
}