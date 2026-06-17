package com.example.alldoccompose.ui.graph

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.example.alldoccompose.ui.common.addScreenWithTransitions
import com.example.alldoccompose.ui.screens.BatteryInfoScreen
import com.example.alldoccompose.ui.screens.BookmarkScreen
import com.example.alldoccompose.ui.screens.HomeScreen
import com.example.alldoccompose.ui.screens.RecentScreen

@Composable
fun DashboardNavGraph(
    navController: NavHostController,
    context: Context = LocalContext.current
) {
    NavHost(
        modifier = Modifier,
        navController = navController,
        startDestination = NavRoute.HomeScreenRoute.route
    ) {
        addHomeScreen(navController, this)
        addRecentScreen(navController, this)
        addBookmarkScreen(navController, this)


        addSaveScreen(navController, this)
        addExitScreen(navController, this)
        addBatteryInfoScreen(navController, this)

    }
}

private fun addHomeScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(route = NavRoute.HomeScreenRoute.route) {
        HomeScreen(navController = navController)
    }
}

private fun addRecentScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(route = NavRoute.RecentScreenRoute.route) {
        RecentScreen(navController = navController)
    }
}

private fun addBookmarkScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.BookmarkScreenRoute.route
    ) {
        BookmarkScreen(navController)
    }
}


private fun addSaveScreen(
    navController: NavHostController,
    navGraphBuilder: NavGraphBuilder
) {
//    navGraphBuilder.addScreenWithTransitions(
//        route = NavRoute.SaveScreen.route.plus("/{$imageUriKey}"),
//        arguments = listOf(navArgument(imageUriKey) {
//            type = NavType.StringType
//        })
//    ) {
//        val selectedImageUri = it.arguments?.getString(imageUriKey)
//        SaveNShareScreen(navController, selectedImageUri)
//    }
}

private fun addExitScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.ExitScreenRoute.route
    ) {
//        ExitScreen(navController)
    }
}
private fun addBatteryInfoScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.BatteryInfoScreen.route
    ) {
        BatteryInfoScreen(navController)
    }
}


val bottomBarRoutes =
    setOf(
        NavRoute.HomeScreenRoute.route,
        NavRoute.RecentScreenRoute.route,
        NavRoute.BookmarkScreenRoute.route
    )