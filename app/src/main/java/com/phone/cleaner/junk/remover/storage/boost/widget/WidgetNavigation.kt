package com.phone.cleaner.junk.remover.storage.boost.widget

import android.content.Intent
import com.phone.cleaner.junk.remover.storage.boost.notification.daily.NotificationCandidate
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute

object WidgetNavigation {

    const val EXTRA_WIDGET_TARGET = "widget_target_screen"

    private val supportedTargets = NotificationCandidate.entries.map { it.route }.toSet() +
        NavRoute.ToolsScreenRoute.route

    private var pendingDestination: String? = null

    var onNavigateRequest: ((String) -> Unit)? = null

    fun handleIntent(intent: Intent?) {
        val target = intent?.getStringExtra(EXTRA_WIDGET_TARGET) ?: return
        if (target !in supportedTargets) return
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
