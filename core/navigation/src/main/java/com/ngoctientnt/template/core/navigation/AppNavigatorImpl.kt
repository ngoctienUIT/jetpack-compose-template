package com.ngoctientnt.template.core.navigation

import androidx.navigation3.runtime.NavKey

class AppNavigatorImpl(
    private val appBackStack: AppBackStack,
) : AppNavigator {

    override fun navigate(route: NavKey) {
        appBackStack.navigate(route)
    }

    override fun replace(route: NavKey) {
        appBackStack.replace(route)
    }

    override fun replaceAll(route: NavKey) {
        appBackStack.replaceAll(route)
    }

    override fun pop() {
        appBackStack.pop()
    }

    override fun popToRoot() {
        appBackStack.popToRoot()
    }

    override val canPop: Boolean
        get() = appBackStack.canPop
}
