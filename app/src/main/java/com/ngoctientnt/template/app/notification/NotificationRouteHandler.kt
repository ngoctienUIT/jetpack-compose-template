package com.ngoctientnt.template.app.notification

import android.content.Intent
import com.ngoctientnt.template.app.navigation.BottomNavTab
import com.ngoctientnt.template.core.navigation.AppNavigator
import com.ngoctientnt.template.core.navigation.DetailRoute
import com.ngoctientnt.template.core.navigation.MainRoute
import com.ngoctientnt.template.core.notification.NotificationHelper
import com.ngoctientnt.template.core.notification.NotificationRoutes
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationRouteHandler @Inject constructor() {

    fun handleIntent(intent: Intent?, appNavigator: AppNavigator) {
        if (intent?.getBooleanExtra(NotificationHelper.EXTRA_FROM_NOTIFICATION, false) != true) {
            return
        }

        when (intent.getStringExtra(NotificationHelper.EXTRA_ROUTE)) {
            NotificationRoutes.HOME -> appNavigator.replaceAll(MainRoute(tab = BottomNavTab.HOME.name))
            NotificationRoutes.PROFILE -> appNavigator.replaceAll(MainRoute(tab = BottomNavTab.PROFILE.name))
            NotificationRoutes.DETAIL -> {
                val id = intent.getStringExtra(NotificationHelper.EXTRA_DETAIL_ID) ?: return
                appNavigator.navigate(DetailRoute(id = id))
            }
        }

        intent.removeExtra(NotificationHelper.EXTRA_FROM_NOTIFICATION)
    }
}
