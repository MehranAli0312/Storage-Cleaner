package com.phone.cleaner.junk.remover.storage.boost.ui.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.ads.AdsManager
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.data.local.NetworkConnectivityChecker
import com.phone.cleaner.junk.remover.storage.boost.notification.daily.NotificationStateStore
import com.phone.cleaner.junk.remover.storage.boost.notification.daily.NotificationTapTracker
import com.phone.cleaner.junk.remover.storage.boost.ui.common.applyAppImmersiveSystemBars
import com.phone.cleaner.junk.remover.storage.boost.ui.firebaseRemote.AppFirebaseRemote
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.MainScreen
import com.phone.cleaner.junk.remover.storage.boost.widget.WidgetNavigation
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

class MainActivity : AppCompatActivity() {

    private val notificationStateStore: NotificationStateStore by inject()
    private val adsManager: AdsManager by inject()
    private val appFirebaseRemote: AppFirebaseRemote by inject()
    private val networkConnectivityChecker: NetworkConnectivityChecker by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Default app theme is dark; avoid light system-bar contrast before Compose applies theme.
        val darkBar = ContextCompat.getColor(this, R.color.background_dark)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(darkBar),
            navigationBarStyle = SystemBarStyle.dark(darkBar),
        )
        // Global immersive + native transient swipe (also reinforced by AppSystemBars).
        window.applyAppImmersiveSystemBars()
        handleLaunchIntent(intent)

        startAdsForFirstActivity()

        goToNext()
    }

    /**
     * The two ad prerequisites that need an Activity or a network, started the moment there is one.
     *
     * Neither blocks the UI: the splash is already composing while these run, and it waits on the
     * Remote Config result with a ceiling rather than on either of these coroutines.
     */
    private fun startAdsForFirstActivity() {
        // The UMP form, if this user is due one. Cached consent was already applied during
        // Application#onCreate, so a returning user in a region that needs no form sees nothing.
        lifecycleScope.launch {
            runCatching { adsManager.requestConsent(this@MainActivity) }
        }

        // Remote Config itself is started from MyApp, a beat earlier than any Activity exists.
        // A fetch that failed because the device was offline is worth one more try when it comes
        // back. `drop(1)` skips the checker's replay of the state we already had at subscribe time.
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
        // Re-apply after focus returns (e.g. settings / other app) without per-screen controllers.
        if (hasFocus) {
            window.applyAppImmersiveSystemBars()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleLaunchIntent(intent)
    }

    /**
     * Records that the user came to the app themselves.
     *
     * The daily planner skips a day the user has already visited, which is the difference
     * between an app that reminds and an app that nags. `onResume` rather than `onCreate`
     * so a return from the recents list counts as a visit too.
     */
    override fun onResume() {
        super.onResume()
        lifecycleScope.launch {
            runCatching { notificationStateStore.recordAppOpen(System.currentTimeMillis()) }
        }
    }

    /**
     * A notification tap is measured here and routed by the same widget path.
     *
     * The tracker only reads the analytics extras; where the user lands is still decided by
     * [WidgetNavigation], so a notification and a widget reach a feature screen the same
     * way and neither of them can land on the dashboard by accident.
     */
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
