package com.phone.cleaner.junk.remover.storage.boost.ui.graph

import androidx.navigation.NavController
import com.phone.cleaner.junk.remover.storage.boost.notification.daily.NotificationTapTracker
import java.net.URLEncoder

/**
 * Every clean in the app ends here, whichever screen started it.
 *
 * That makes it the one place worth recording the freed total from: the weekly report reads
 * the running sum, and a clean that follows a notification tap is what `notif_led_to_clean`
 * is attributed to. Hooking it here rather than in each feature is why no future clean flow
 * can be added and silently go unmeasured.
 */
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

/** Clears the entire nav graph stack and lands on [route]. */
fun NavController.navigateClearingBackStack(route: String) {
    navigate(route) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}

/**
 * Clears the stack, restores Home as root, then opens [route] on top.
 * Back from [route] returns to Home — never to intermediate/success screens.
 */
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
