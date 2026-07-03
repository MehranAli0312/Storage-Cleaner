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
import com.example.alldoccompose.ui.screens.HomeScreen
import com.example.alldoccompose.ui.screens.JunkCleanerScreen
import com.example.alldoccompose.ui.screens.SettingScreen
import com.example.alldoccompose.ui.screens.ToolsScreen
import com.example.alldoccompose.ui.screens.WACleanerScreen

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
        addToolsScreen(navController, this)
        addSettingScreen(navController, this)
        addExitScreen(navController, this)

        addSaveScreen(navController, this)

        addJunkCleanerScreen(navController, this)
        addWACleanerScreen(navController, this)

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

private fun addToolsScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(route = NavRoute.ToolsScreenRoute.route) {
        ToolsScreen(navController = navController)
    }
}

private fun addSettingScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.SettingScreenRoute.route
    ) {
        SettingScreen(navController)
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
        route = NavRoute.BatteryInfoScreenRoute.route
    ) {
        BatteryInfoScreen(navController)
    }
}

private fun addJunkCleanerScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.JunkCleanerScreenRoute.route
    ) {
        JunkCleanerScreen(navController)
    }
}

private fun addWACleanerScreen(
    navController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(
        route = NavRoute.WACleanerScreenRoute.route
    ) {
        WACleanerScreen(navController)
    }
}


val bottomBarRoutes =
    setOf(
        NavRoute.HomeScreenRoute.route,
        NavRoute.ToolsScreenRoute.route,
        NavRoute.SettingScreenRoute.route
    )