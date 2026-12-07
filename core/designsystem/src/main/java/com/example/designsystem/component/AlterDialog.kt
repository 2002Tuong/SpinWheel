package com.example.designsystem.component

import android.widget.Space
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.example.designsystem.R
import com.example.designsystem.theme.SpinWheelTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SWConfirmDialog(
    onDismissRequest: () -> Unit,
    onOkClick: () -> Unit,
    onCancelClick: () -> Unit,
    modifier: Modifier = Modifier,
    messageContent: @Composable ColumnScope.() -> Unit,
    confirmText: @Composable () -> Unit = {
        Text(stringResource(R.string.add))
    },
    cancelText: @Composable () -> Unit = {
        Text(stringResource(R.string.cancel))
    },
) {
    BasicAlertDialog(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .widthIn(max = 520.dp)
                .cartoonCard(
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.extraLarge,
                    shadowOffset = 6.dp,
                )
        )  {
            Column(
                modifier = Modifier
                    .wrapContentSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                messageContent()
                Spacer(modifier = modifier.height(20.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SWDeniedButton(
                        onClick = onCancelClick,
                        modifier = Modifier.weight(0.8f)
                    ) {
                        ProvideTextStyle(MaterialTheme.typography.titleSmall) {
                            cancelText()
                        }
                    }

                    SWButton(
                        onClick = onOkClick,
                        modifier = Modifier.weight(0.8f)) {
                        ProvideTextStyle(MaterialTheme.typography.titleSmall) {
                            confirmText()
                        }
                    }
                }
            }


        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SWAlertDialog(
    onDismissRequest: () -> Unit,
    onOkClick: () -> Unit,
    modifier: Modifier = Modifier,
    messageContent: @Composable ColumnScope.() -> Unit,
    confirmText: @Composable () -> Unit = {
        Text(stringResource(R.string.add))
    },
) {
    BasicAlertDialog(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .widthIn(max = 520.dp)
                .cartoonCard(
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.extraLarge,
                    shadowOffset = 6.dp,
                )
        )  {
            Column(
                modifier = Modifier
                    .widthIn(300.dp, 480.dp)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                messageContent()
                Spacer(modifier = modifier.height(20.dp))
                SWButton(
                    onClick = onOkClick,
                    modifier = Modifier) {
                    ProvideTextStyle(MaterialTheme.typography.titleSmall) {
                        confirmText()
                    }
                }
            }


        }
    }
}

@Preview
@Composable
private fun SWConfirmDialogPreview() {
    SpinWheelTheme {
        SWConfirmDialog(
            onDismissRequest = {},
            onOkClick ={},
            onCancelClick = {},
            messageContent = {

                    Text("We have a winner",
                        style = MaterialTheme.typography.bodyLarge)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Rice",
                        style = MaterialTheme.typography.titleLarge)

            }
        )
    }
}

@Preview
@Composable
private fun SWAlertDialogPreview() {
    SpinWheelTheme {
        SWAlertDialog(
            onDismissRequest = {},
            onOkClick ={},
            messageContent = {
                Text("We have a winner",
                    style = MaterialTheme.typography.bodyLarge)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Rice",
                    style = MaterialTheme.typography.titleLarge)

            }
        )
    }
}