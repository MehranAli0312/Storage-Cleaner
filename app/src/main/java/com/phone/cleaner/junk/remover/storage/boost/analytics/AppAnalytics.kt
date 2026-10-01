package com.phone.cleaner.junk.remover.storage.boost.analytics

import com.google.firebase.Firebase
import com.google.firebase.analytics.analytics

object AppAnalytics {

    private const val FIRST_SESSION_PREFIX = "first_"
    private const val FEATURE_SUFFIX = "_feature"

    private var isFirstSession = false
    private var lastScreenEvent: String? = null

    fun splash(isFirstSession: Boolean) {
        this.isFirstSession = isFirstSession
        screen(AnalyticsScreen.SPLASH)
    }

    fun screen(screen: AnalyticsScreen) {
        val event = if (isFirstSession) FIRST_SESSION_PREFIX + screen.eventName else screen.eventName
        if (event == lastScreenEvent) return
        lastScreenEvent = event
        log(event)
    }

    fun feature(name: String) {
        log(name + FEATURE_SUFFIX)
    }

    private fun log(event: String) {
        runCatching { Firebase.analytics.logEvent(event, null) }
    }
}
