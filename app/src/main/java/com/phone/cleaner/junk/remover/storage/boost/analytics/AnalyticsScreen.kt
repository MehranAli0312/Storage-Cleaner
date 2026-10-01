package com.phone.cleaner.junk.remover.storage.boost.analytics

import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute

enum class AnalyticsScreen(val route: String, val eventName: String) {
    SPLASH(NavRoute.SplashScreenRoute.route, "splash"),
    LANGUAGE(NavRoute.LanguageScreenRoute.route, "language"),
    ONBOARDING(NavRoute.OnboardScreenRoute.route, "onboarding"),
    STORAGE_PERMISSION(NavRoute.StoragePermissionScreenRoute.route, "storage_permission"),
    PREMIUM(NavRoute.SplashProScreenRoute.route, "premium"),
    HOME(NavRoute.DashboardScreenRoute.route, "home");

    companion object {
        fun fromRoute(route: String?): AnalyticsScreen? =
            entries.firstOrNull { it.route == route }
    }
}
