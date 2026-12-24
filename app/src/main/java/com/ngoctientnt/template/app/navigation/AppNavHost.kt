package com.ngoctientnt.template.app.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.ngoctientnt.template.app.main.MainScreen
import com.ngoctientnt.template.app.splash.SplashScreen
import com.ngoctientnt.template.core.navigation.AppBackStack
import com.ngoctientnt.template.core.navigation.AppNavigator
import com.ngoctientnt.template.core.navigation.LocalAppNavigator
import com.ngoctientnt.template.core.navigation.MainRoute
import com.ngoctientnt.template.core.navigation.NavEntryInstaller
import com.ngoctientnt.template.core.navigation.SplashRoute

private val DRAWS_BEHIND_NAVIGATION_BAR = mapOf("drawsBehindNavigationBar" to true)

/** Keeps every screen above the system navigation bar, except MainScreen, whose tab bar extends behind it. */
private val navigationBarDecorator = NavEntryDecorator<NavKey> { entry ->
    val padding = if (entry.metadata == DRAWS_BEHIND_NAVIGATION_BAR) Modifier else Modifier.navigationBarsPadding()
    Box(modifier = padding) { entry.Content() }
}

@Composable
fun AppNavHost(
    appBackStack: AppBackStack,
    appNavigator: AppNavigator,
    entryInstallers: Set<NavEntryInstaller>,
) {
    val backStack = rememberNavBackStack(SplashRoute)

    LaunchedEffect(backStack) {
        appBackStack.attach(backStack)
    }

    CompositionLocalProvider(LocalAppNavigator provides appNavigator) {
        NavDisplay(
            backStack = backStack,
            onBack = appBackStack::pop,
            // The app draws edge to edge. Handled here once, so no screen hides under the status bar or
            // keyboard. navigationBarDecorator does the same for the bottom.
            modifier = Modifier
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                )
                .imePadding(),
            // Scope ViewModels and saved state to each entry, not to the Activity.
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
                navigationBarDecorator,
            ),
            transitionSpec = AppNavTransitions.push,
            popTransitionSpec = AppNavTransitions.pop,
            predictivePopTransitionSpec = AppNavTransitions.predictivePop,
            entryProvider = entryProvider {
                entry<SplashRoute> { SplashScreen() }
                entry<MainRoute>(metadata = DRAWS_BEHIND_NAVIGATION_BAR) { route ->
                    MainScreen(initialTab = BottomNavTab.fromName(route.tab))
                }
                entryInstallers.forEach { install -> install() }
            },
        )
    }
}
