package com.example.alldoccompose.ui.graph

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.example.alldoccompose.ui.common.addScreenWithTransitions
import com.example.alldoccompose.ui.screens.DashboardScreen
import com.example.alldoccompose.ui.screens.SplashScreen

@Composable
fun AppNavGraph(
    navParentController: NavHostController,
//    darkMode: MutableState<Boolean>,
    context: Context = LocalContext.current
) {
    NavHost(
        modifier = Modifier,
        navController = navParentController,
        startDestination = NavRoute.SplashScreenRoute.route
    ) {
        addSplashScreen(navParentController, this)
        addDashboardScreen(navParentController, this)
    }
}

private fun addSplashScreen(
    navParentController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(route = NavRoute.SplashScreenRoute.route) {
        SplashScreen(navParentController = navParentController)
    }
}


private fun addDashboardScreen(
    navParentController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.DashboardScreenRoute.route
    ) {
        DashboardScreen(navParentController)
    }
}



