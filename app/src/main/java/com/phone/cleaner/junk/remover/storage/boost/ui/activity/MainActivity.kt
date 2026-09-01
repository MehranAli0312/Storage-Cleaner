package com.phone.cleaner.junk.remover.storage.boost.ui.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.notification.daily.NotificationStateStore
import com.phone.cleaner.junk.remover.storage.boost.notification.daily.NotificationTapTracker
import com.phone.cleaner.junk.remover.storage.boost.ui.common.applyAppImmersiveSystemBars
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.MainScreen
import com.phone.cleaner.junk.remover.storage.boost.widget.WidgetNavigation
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

class MainActivity : AppCompatActivity() {

    private val notificationStateStore: NotificationStateStore by inject()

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

        goToNext()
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
