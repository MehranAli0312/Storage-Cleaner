package com.phone.cleaner.junk.remover.storage.boost.ui.graph

import androidx.navigation.NavController
import java.net.URLEncoder

fun NavController.navigateToSuccess(
    deletedCount: Int,
    freedBytes: Long,
    callerRoute: String? = null,
) {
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
