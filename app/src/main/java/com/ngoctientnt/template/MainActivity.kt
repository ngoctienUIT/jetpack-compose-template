package com.ngoctientnt.template

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ngoctientnt.template.app.App
import com.ngoctientnt.template.app.notification.NotificationRouteHandler
import com.ngoctientnt.template.core.appinfo.AppInfoManager
import com.ngoctientnt.template.core.auth.social.FacebookAuthCallbackRegistrar
import com.ngoctientnt.template.core.designsystem.theme.AppTheme
import com.ngoctientnt.template.core.navigation.AppBackStack
import com.ngoctientnt.template.core.navigation.AppNavigator
import com.ngoctientnt.template.core.navigation.NavEntryInstaller
import com.ngoctientnt.template.core.notification.FcmTokenManager
import com.ngoctientnt.template.core.settings.theme.AppThemeMode
import com.ngoctientnt.template.core.settings.theme.ThemeRepository
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @Inject
    lateinit var appBackStack: AppBackStack

    @Inject
    lateinit var appNavigator: AppNavigator

    @Inject
    lateinit var fcmTokenManager: FcmTokenManager

    @Inject
    lateinit var notificationRouteHandler: NotificationRouteHandler

    @Inject
    lateinit var appInfoManager: AppInfoManager

    @Inject
    lateinit var themeRepository: ThemeRepository

    @Inject
    lateinit var navEntryInstallers: Set<@JvmSuppressWildcards NavEntryInstaller>

    @Inject
    lateinit var facebookAuthCallbackRegistrar: FacebookAuthCallbackRegistrar

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { /* Permission result is handled by the system notification settings. */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        facebookAuthCallbackRegistrar.register(this)
        enableEdgeToEdge()
        requestNotificationPermissionIfNeeded()
        fetchFcmToken()
        handleNotificationIntent(intent)

        setContent {
            val themeMode by themeRepository.currentThemeMode
                .collectAsStateWithLifecycle(initialValue = AppThemeMode.current())

            AppTheme(themeMode = themeMode) {
                App(
                    appBackStack = appBackStack,
                    appNavigator = appNavigator,
                    appInfoManager = appInfoManager,
                    navEntryInstallers = navEntryInstallers,
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleNotificationIntent(intent)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return

        val granted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED

        if (!granted) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun fetchFcmToken() {
        fcmTokenManager.fetchToken()
    }

    private fun handleNotificationIntent(intent: Intent?) {
        notificationRouteHandler.handleIntent(intent, appNavigator)
    }
}
