package com.phone.cleaner.junk.remover.storage.boost.ui.activity

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.phone.cleaner.junk.remover.storage.boost.ads.ExternalScreenLaunch
import com.phone.cleaner.junk.remover.storage.boost.permission.PermissionGuide
import com.phone.cleaner.junk.remover.storage.boost.permission.PermissionGuideOverlay
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.MyAppTheme

class PermissionGuideActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val guide = PermissionGuide.fromKey(intent.getStringExtra(EXTRA_GUIDE_KEY))
        if (guide == null) {
            finish()
            return
        }
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        setContent {
            MyAppTheme {
                PermissionGuideOverlay(
                    guide = guide,
                    onDismiss = ::finish,
                )
            }
        }
    }

    // The settings screen underneath takes over once the guide closes (button or back).
    override fun finish() {
        ExternalScreenLaunch.mark()
        super.finish()
    }

    companion object {
        private const val EXTRA_GUIDE_KEY = "permission_guide_key"

        fun createIntent(context: Context, guideKey: String): Intent =
            Intent(context, PermissionGuideActivity::class.java)
                .putExtra(EXTRA_GUIDE_KEY, guideKey)
    }
}
