package com.phone.cleaner.junk.remover.storage.boost.ui.graph

import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavController
import androidx.navigation.NavOptionsBuilder
import com.phone.cleaner.junk.remover.storage.boost.notification.daily.NotificationTapTracker
import java.net.URLEncoder

private const val NAVIGATION_CLICK_INTERVAL_MS = 500L
private var lastNavigationClickAtMs = 0L

fun NavController.acceptNavigationClick(): Boolean {
    if (currentBackStackEntry?.lifecycle?.currentState != Lifecycle.State.RESUMED) return false
    val now = SystemClock.elapsedRealtime()
    if (now - lastNavigationClickAtMs < NAVIGATION_CLICK_INTERVAL_MS) return false
    lastNavigationClickAtMs = now
    return true
}

fun NavController.navigateOnClick(route: String, builder: NavOptionsBuilder.() -> Unit = {}) {
    if (acceptNavigationClick()) navigate(route, builder)
}

fun NavController.popBackStackOnClick() {
    if (acceptNavigationClick()) popBackStack()
}

fun NavController.callerRouteOrHome(): String {
    val previousRoute = previousBackStackEntry?.destination?.route.orEmpty()
    val isNavigable = previousRoute.isNotBlank() && !previousRoute.contains('{')
    return if (isNavigable) previousRoute else NavRoute.HomeScreenRoute.route
}

@Composable
fun rememberCallerRoute(navController: NavController): String =
    remember(navController) { navController.callerRouteOrHome() }

fun NavController.navigateToSuccess(
    deletedCount: Int,
    freedBytes: Long,
    callerRoute: String? = null,
    failedCount: Int = 0,
) {
    NotificationTapTracker.onCleanCompleted(freedBytes)

    val finalCallerRoute = URLEncoder.encode(
        callerRoute ?: currentBackStackEntry?.destination?.route ?: "",
        "UTF-8",
    )
    navigate(
        NavRoute.SuccessScreenRoute.createRoute(
            deletedCount = deletedCount,
            failedCount = failedCount,
            freedBytes = freedBytes,
            callerRoute = finalCallerRoute,
        ),
    ) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}

fun NavController.navigateToCleanerProcessing(callerRoute: String) {
    navigate(
        NavRoute.CleanerProcessingScreenRoute.createRoute(URLEncoder.encode(callerRoute, "UTF-8")),
    ) {
        launchSingleTop = true
    }
}

fun NavController.navigateClearingBackStack(route: String) {
    navigate(route) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}

fun NavController.navigateFromHomeClearingBackStack(route: String) {
    val home = NavRoute.HomeScreenRoute.route
    if (route == home) {
        navigateClearingBackStack(home)
        return
    }
    navigate(home) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
    navigate(route) {
        launchSingleTop = true
    }
}
