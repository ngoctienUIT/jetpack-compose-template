package com.ngoctientnt.template.core.navigation

import androidx.compose.runtime.compositionLocalOf

val LocalAppNavigator = compositionLocalOf<AppNavigator> {
    error("AppNavigator is not provided. Wrap content with App() root composable.")
}
