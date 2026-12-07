package com.example.roulette.component

import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.example.roulette.R
import androidx.compose.ui.res.stringResource
import com.example.ui.utils.clickableWithNoEffect
import com.example.designsystem.component.cartoonCard

@Composable
fun MenuOption(
    removeSpinWheel: () -> Unit,
    onClose:() -> Unit,
    modifier: Modifier = Modifier,
    offSet: IntOffset = IntOffset.Zero
) {

    Popup(
        onDismissRequest = onClose,
        offset = offSet,
        properties = PopupProperties(focusable = true)
    ) {
        Box(
            modifier = modifier
                .cartoonCard(
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.medium,
                    shadowOffset = 3.dp,
                )
                .padding(horizontal = 12.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.error) {
                Option(
                    iconRes = R.drawable.icon_delete,
                    option = stringResource(R.string.remove_action),
                    onClick = {
                        removeSpinWheel()
                        onClose()
                    }
                )
            }
        }
    }

}

@Composable
fun Option(
    iconRes: Int,
    option: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.clickableWithNoEffect(onClick)
    ) {
        Icon(painterResource(iconRes), contentDescription = null)
        Spacer(modifier = Modifier.width(10.dp))
        Text(option, style = MaterialTheme.typography.labelSmall)
    }
}
