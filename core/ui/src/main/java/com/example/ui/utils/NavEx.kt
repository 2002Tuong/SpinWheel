package com.example.ui.utils

import androidx.navigation.NavOptionsBuilder

fun NavOptionsBuilder.popToRoot() {
    popUpTo(0) // Clear all backstack
}