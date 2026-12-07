package com.example.home.screen.setting

import com.example.designsystem.component.centeredMaxWidth
import android.app.Activity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.designsystem.theme.SpinWheelTheme
import com.example.home.R
import com.example.ui.component.NavigationBackButtonWithNoEffect
import com.example.ui.component.NavigationTopBarTitle
import com.example.ui.utils.clickableWithNoEffect
import com.example.utils.share

@Composable
fun SettingScreen(
    onBackClick: () -> Unit,
    onNavigateToMusic: () -> Unit,
    onNavigateToLanguage: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingViewModel = hiltViewModel()
) {
    SettingContent(
        onBackClick = onBackClick,
        onNavigateToMusic = onNavigateToMusic,
        onNavigateToLanguage = onNavigateToLanguage,
        modifier = modifier
    )
}

@Composable
private fun SettingContent(
    onBackClick: () -> Unit,
    onNavigateToMusic: () -> Unit,
    onNavigateToLanguage: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .centeredMaxWidth()
            .padding(16.dp)
    ) {
        NavigationTopBarTitle(
            navigationButton = {
                NavigationBackButtonWithNoEffect(onClick = onBackClick)
            },
            titleContent = {
                Text(text = stringResource(R.string.setting))
            }
        )

        Spacer(modifier = Modifier.height(16.dp))
        // Music item (separated)
        SettingItem(
            iconRes = R.drawable.ic_music,
            title = "Music",
            onClick = onNavigateToMusic,
            modifier = Modifier.clip(MaterialTheme.shapes.small)
        )

        Spacer(modifier = Modifier.height(16.dp)) // Space instead of Divider


        val activity = LocalContext.current as Activity
        val appStoreLink = stringResource(R.string.app_store_link)
        // Grouped items
        Column(
            modifier = Modifier.clip(MaterialTheme.shapes.small)
        ) {
            SettingItem(
                iconRes = R.drawable.ic_language,
                title = "Language",
                onClick = onNavigateToLanguage
            )
            SettingItem(
                iconRes = R.drawable.ic_star,
                title = "Rate",
                onClick = { /* Handle click */ }
            )
            SettingItem(
                iconRes = R.drawable.ic_feedback,
                title = "Feedback",
                onClick = { /* Handle click */ }
            )
            SettingItem(
                iconRes = R.drawable.ic_share,
                title = "Share with Friend",
                onClick = { activity.share("I suggest this app : $appStoreLink") }
            )
            SettingItem(
                iconRes = R.drawable.ic_policy,
                title = "Privacy Policy",
                onClick = { /* Handle click */ }
            )
        }
    }
}

@Composable
private fun SettingItem(
    iconRes: Int,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ListItem(
        leadingContent = {
            Icon(
                painterResource(iconRes),
                contentDescription = title,
                tint = Color.Black
            )
        },
        headlineContent = { Text(title) },
        modifier = modifier.clickableWithNoEffect(onClick = onClick),
    )
}

@Preview
@Composable
private fun SettingContentPreview() {
    SpinWheelTheme {
        SettingContent(
            onBackClick = {},
            onNavigateToMusic = {},
            onNavigateToLanguage = {})
    }
}