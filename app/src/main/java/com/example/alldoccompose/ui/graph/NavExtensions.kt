package com.example.alldoccompose.ui.graph

import androidx.navigation.NavController

fun NavController.navigateToMoreFeatureSuccess() {
    navigate(NavRoute.MoreFeatureSuccessScreenRoute.route) {
        popUpTo(NavRoute.HomeScreenRoute.route) {
            inclusive = false
        }
        launchSingleTop = true
    }
}
