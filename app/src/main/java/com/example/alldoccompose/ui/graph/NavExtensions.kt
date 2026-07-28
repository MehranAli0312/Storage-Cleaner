package com.example.alldoccompose.ui.graph

import androidx.navigation.NavController
import java.net.URLEncoder

fun NavController.navigateToMoreFeatureSuccess(callerRoute: String? = null) {
    val finalCallerRoute = callerRoute ?: currentBackStackEntry?.destination?.route ?: ""
    navigate(NavRoute.MoreFeatureSuccessScreenRoute.createRoute(finalCallerRoute)) {
        popUpTo(NavRoute.HomeScreenRoute.route) {
            inclusive = false
        }
        launchSingleTop = true
    }
}

fun NavController.navigateToDeletionSuccess(
    deletedCount: Int,
    freedBytes: Long,
    callerRoute: String? = null,
) {
    val finalCallerRoute = URLEncoder.encode(
        callerRoute ?: currentBackStackEntry?.destination?.route ?: "",
        "UTF-8",
    )
    navigate(
        NavRoute.DeletionSuccessScreenRoute.createRoute(
            deletedCount = deletedCount,
            freedBytes = freedBytes,
            callerRoute = finalCallerRoute,
        ),
    ) {
        popUpTo(NavRoute.HomeScreenRoute.route) {
            inclusive = false
        }
        launchSingleTop = true
    }
}
