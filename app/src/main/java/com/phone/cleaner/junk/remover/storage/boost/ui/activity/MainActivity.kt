package com.phone.cleaner.junk.remover.storage.boost.ui.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.withResumed
import com.example.common.Constants
import com.example.common.update.InAppUpdateManager
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.data.local.NetworkConnectivityChecker
import com.phone.cleaner.junk.remover.storage.boost.notification.daily.NotificationStateStore
import com.phone.cleaner.junk.remover.storage.boost.notification.daily.NotificationTapTracker
import com.phone.cleaner.junk.remover.storage.boost.ui.common.applyAppImmersiveSystemBars
import com.phone.cleaner.junk.remover.storage.boost.ui.firebaseRemote.AppFirebaseRemote
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.MainScreen
import com.phone.cleaner.junk.remover.storage.boost.util.MediaDeleteConsent
import com.phone.cleaner.junk.remover.storage.boost.widget.WidgetNavigation
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

class MainActivity : AppCompatActivity() {

    private val notificationStateStore: NotificationStateStore by inject()
    private val appFirebaseRemote: AppFirebaseRemote by inject()
    private val networkConnectivityChecker: NetworkConnectivityChecker by inject()
    private val inAppUpdateManager = InAppUpdateManager(this)
    private val mediaDeleteLauncher = registerForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult(),
        MediaDeleteConsent::onResult,
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MediaDeleteConsent.bind(mediaDeleteLauncher)
        val darkBar = ContextCompat.getColor(this, R.color.background_dark)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(darkBar),
            navigationBarStyle = SystemBarStyle.dark(darkBar),
        )
        window.applyAppImmersiveSystemBars()
        handleLaunchIntent(intent)

        observeRemoteConfigRetry()
        observeAppUpdateConfig()

        goToNext()
    }

    private fun observeAppUpdateConfig() {
        lifecycleScope.launch {
            Constants.splashEnded.first { ended -> ended }
            appFirebaseRemote.appUpdateConfig
                .filter { config -> config.versionCode > 0 }
                .distinctUntilChanged()
                .collect { config ->
                    withResumed {
                        inAppUpdateManager.checkForUpdate(
                            requiredVersionCode = config.versionCode,
                            forceUpdate = config.forceUpdate,
                        )
                    }
                }
        }
    }

    private fun observeRemoteConfigRetry() {
        lifecycleScope.launch {
            runCatching {
                networkConnectivityChecker.observeActiveInternet()
                    .drop(1)
                    .filter { isOnline -> isOnline }
                    .collect { appFirebaseRemote.refreshIfFetchFailed() }
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            window.applyAppImmersiveSystemBars()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleLaunchIntent(intent)
    }

    override fun onDestroy() {
        MediaDeleteConsent.unbind(mediaDeleteLauncher)
        super.onDestroy()
    }

    override fun onResume() {
        super.onResume()
        lifecycleScope.launch {
            runCatching { notificationStateStore.recordAppOpen(System.currentTimeMillis()) }
        }
    }

    private fun handleLaunchIntent(intent: Intent?) {
        NotificationTapTracker.onActivityIntent(intent)
        WidgetNavigation.handleIntent(intent)
    }

    private fun goToNext() {
        setContent {
            MainScreen()
        }
    }
}
