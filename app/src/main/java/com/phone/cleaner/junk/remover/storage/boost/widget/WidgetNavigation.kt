package com.phone.cleaner.junk.remover.storage.boost.widget

import android.content.Context
import android.content.Intent
import com.phone.cleaner.junk.remover.storage.boost.ui.activity.MainActivity
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute

/**
 * Step 4 helper: widget click se app mein sahi screen open karne ke liye.
 * Widget → MainActivity (Intent extra) → Dashboard → JunkCleanerScreen
 */
object WidgetNavigation {

    const val EXTRA_WIDGET_TARGET = "widget_target_screen"

    private var pendingDestination: String? = null

    /** Dashboard load hone ke baad navigation trigger karne ke liye callback */
    var onNavigateRequest: ((String) -> Unit)? = null

    fun createJunkCleanerIntent(context: Context): Intent {
        return Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_WIDGET_TARGET, NavRoute.JunkCleanerScreenRoute.route)
        }
    }

    fun handleIntent(intent: Intent?) {
        val target = intent?.getStringExtra(EXTRA_WIDGET_TARGET) ?: return
        val callback = onNavigateRequest
        if (callback != null) {
            callback(target)
        } else {
            pendingDestination = target
        }
    }

    fun consumePendingDestination(): String? {
        return pendingDestination.also { pendingDestination = null }
    }

    fun hasPendingDestination(): Boolean = pendingDestination != null
}
