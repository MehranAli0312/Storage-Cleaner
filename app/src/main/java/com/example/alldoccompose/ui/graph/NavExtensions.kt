package com.example.alldoccompose.ui.graph

import androidx.navigation.NavController

fun NavController.navigateToMoreFeatureSuccess(callerRoute: String? = null) {
    val finalCallerRoute = callerRoute ?: currentBackStackEntry?.destination?.route ?: ""
    navigate(NavRoute.MoreFeatureSuccessScreenRoute.createRoute(finalCallerRoute)) {
        popUpTo(NavRoute.HomeScreenRoute.route) {
            inclusive = false
        }
        launchSingleTop = true
    }
}
