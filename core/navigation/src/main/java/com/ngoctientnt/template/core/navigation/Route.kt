package com.ngoctientnt.template.core.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object SplashRoute : NavKey

@Serializable
data object LoginRoute : NavKey

@Serializable
data object SignUpRoute : NavKey

@Serializable
data object ForgotPasswordRoute : NavKey

@Serializable
data class MainRoute(
    /** Name of the bottom tab to open; null opens the first one. */
    val tab: String? = null,
) : NavKey

@Serializable
data class DetailRoute(
    val id: String,
) : NavKey

@Serializable
data object FavoriteRoute : NavKey

@Serializable
data object ThemeSettingsRoute : NavKey

@Serializable
data object LanguageSettingsRoute : NavKey
