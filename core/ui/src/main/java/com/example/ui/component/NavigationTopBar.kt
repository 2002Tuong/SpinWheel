package com.example.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.designsystem.component.CartoonIconButton
import com.example.designsystem.theme.SpinWheelTheme
import com.example.ui.R

@Composable
fun NavigationTopBar(
  modifier: Modifier = Modifier,
  navigationButton: (@Composable () -> Unit)? = null,
  actionButton: (@Composable () -> Unit)? = null,
  titleContent: @Composable () -> Unit
) {

//  val paddingModifier = if (navigationButton != null) {
//    Modifier.padding(
//      start = NavigationTopBarDefaults.topBarHorizontalPadding,
//      end = NavigationTopBarDefaults.topBarHorizontalPadding,
//      bottom = NavigationTopBarDefaults.topBarVerticalPadding
//    )
//  } else {
//    Modifier.padding(
//      horizontal = NavigationTopBarDefaults.topBarHorizontalPadding,
//      vertical = NavigationTopBarDefaults.topBarVerticalPadding
//    )
//  }
  Row(
    modifier = modifier
      .fillMaxWidth()
      .background(Color.Transparent),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Start
  ) {
    navigationButton?.invoke()
    if(navigationButton != null) {
      Spacer(modifier = Modifier.width(20.dp))
    }
    titleContent()
    Spacer(modifier = Modifier.weight(1f))
    actionButton?.invoke()
  }
}

@Composable
fun NavigationTopBarTitle(
  modifier: Modifier = Modifier,
  navigationButton: (@Composable () -> Unit)? = null,
  actionButton: (@Composable () -> Unit)? = null,
  titleContent: @Composable () -> Unit
) {
  val paddingModifier = if (navigationButton != null) {
    Modifier.padding(
      start = NavigationTopBarDefaults.topBarHorizontalPadding,
      end = NavigationTopBarDefaults.topBarHorizontalPadding,
      bottom = NavigationTopBarDefaults.topBarVerticalPadding
    )
  } else {
    Modifier.padding(
      horizontal = NavigationTopBarDefaults.topBarHorizontalPadding,
      vertical = NavigationTopBarDefaults.topBarVerticalPadding
    )
  }

  Box(
    modifier = modifier
      .fillMaxWidth()
      .background(Color.Transparent),
    contentAlignment = Alignment.Center,
  ) {
    Box(modifier = Modifier.align(Alignment.CenterStart)) {
      navigationButton?.invoke()
    }

    ProvideTextStyle(MaterialTheme.typography.headlineSmall) {
      titleContent()
    }

    Box(modifier = Modifier.align(Alignment.CenterEnd)) {
      actionButton?.invoke()
    }

  }
}

@Composable
fun NavigationBackButtonWithNoEffect(
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  CartoonIconButton(onClick = onClick, modifier = modifier, size = 44.dp) {
    Icon(
      painter = painterResource(R.drawable.baseline_arrow_back_ios_24),
      contentDescription = "Back",
      // the ios arrow glyph is not optically centered
      modifier = Modifier.padding(start = 6.dp).size(20.dp)
    )
  }
}

object NavigationTopBarDefaults {
  val titleHorizontalPadding = 12.dp
  val topBarHorizontalPadding = 8.dp
  val topBarVerticalPadding = 16.dp
}


@Preview(showBackground = true)
@Composable
private fun NavigationTopBarPrev() {
  SpinWheelTheme  {
    NavigationTopBar(
      titleContent = {
        Text(text = "Welcome Back!")
      },
      actionButton = {Icon(imageVector = Icons.Default.Settings, contentDescription = null)}
    )
  }
}

@Preview(showBackground = true)
@Composable
private fun NavigationTopBarTitlePrev() {
  SpinWheelTheme  {
    NavigationTopBarTitle(
      titleContent = {
        Text(text = "Welcome Back!")
      },
      actionButton = {Icon(imageVector = Icons.Default.Settings, contentDescription = null)}
    )
  }
}

