package com.ngoctientnt.template.core.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey

/**
 * Registers a feature's screens. Each feature provides one with Hilt `@Provides @IntoSet`, and
 * AppNavHost installs them all, so adding a feature never touches the host.
 */
typealias NavEntryInstaller = EntryProviderScope<NavKey>.() -> Unit
