package com.ngoctientnt.template.core.navigation

import androidx.navigation3.runtime.NavKey

interface AppNavigator {

    fun navigate(route: NavKey)

    fun replace(route: NavKey)

    fun replaceAll(route: NavKey)

    fun pop()

    fun popToRoot()

    val canPop: Boolean
}
