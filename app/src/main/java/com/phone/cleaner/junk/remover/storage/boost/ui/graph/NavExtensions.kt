package com.phone.cleaner.junk.remover.storage.boost.ui.graph

import androidx.navigation.NavController
import com.phone.cleaner.junk.remover.storage.boost.notification.daily.NotificationTapTracker
import java.net.URLEncoder

fun NavController.navigateToSuccess(
    deletedCount: Int,
    freedBytes: Long,
    callerRoute: String? = null,
) {
    NotificationTapTracker.onCleanCompleted(freedBytes)

    val finalCallerRoute = URLEncoder.encode(
        callerRoute ?: currentBackStackEntry?.destination?.route ?: "",
        "UTF-8",
    )
    navigate(
        NavRoute.SuccessScreenRoute.createRoute(
            deletedCount = deletedCount,
            freedBytes = freedBytes,
            callerRoute = finalCallerRoute,
        ),
    ) {
        popUpTo(graph.id) { inclusive = true }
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
