package com.phone.cleaner.junk.remover.storage.boost.ui.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.applyAppImmersiveSystemBars
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.MainScreen
import com.phone.cleaner.junk.remover.storage.boost.widget.WidgetNavigation

class MainActivity : AppCompatActivity() {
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
        WidgetNavigation.handleIntent(intent)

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
        WidgetNavigation.handleIntent(intent)
    }

    private fun goToNext() {
        setContent {
            MainScreen()
        }
    }
}
