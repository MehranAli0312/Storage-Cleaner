package com.example.alldoccompose.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.alldoccompose.ui.common.getActivity
import com.example.alldoccompose.ui.graph.DashboardNavGraph
import com.example.alldoccompose.ui.graph.NavRoute
import com.example.alldoccompose.ui.graph.bottomBarRoutes
import com.example.alldoccompose.ui.screens.bottomBar.BottomNavigationBar
import com.example.alldoccompose.ui.screens.bottomSheet.ExitPopUp
import com.example.alldoccompose.widget.WidgetNavigation

@Composable
fun DashboardScreen(navParentController: NavHostController) {

    val activity = getActivity()
    val bottomNavController = rememberNavController()
    val currentBackStackEntry by bottomNavController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route


    //    pro dialog
    val showExitDialog = rememberSaveable {
        mutableStateOf(false)
    }

    DisposableEffect(bottomNavController) {
        WidgetNavigation.onNavigateRequest = { route ->
            bottomNavController.navigate(route) {
                launchSingleTop = true
            }
        }
        WidgetNavigation.consumePendingDestination()?.let { route ->
            bottomNavController.navigate(route) {
                launchSingleTop = true
            }
        }
        onDispose {
            WidgetNavigation.onNavigateRequest = null
        }
    }

    ExitPopUp(showExitDialog) {
        showExitDialog.value = false
        activity?.finishAffinity()
    }

    BackHandler {
        when (currentRoute) {
            // If the current route is either RecentItem or BookmarkItem, navigate to HomeItem
            NavRoute.ToolsScreenRoute.route, NavRoute.SettingScreenRoute.route -> {
                bottomNavController.navigate(NavRoute.HomeScreenRoute.route) {
                    popUpTo(bottomNavController.graph.id) {
                        inclusive = true
                    }
                    launchSingleTop = true
                }
            }

            else -> {
                showExitDialog.value = true
            }
        }
    }

    // List of routes where the bottom bar should be hidden
    val shouldShowBottomBar = currentRoute in bottomBarRoutes

    Column(modifier = Modifier.fillMaxSize()) {

        Box(modifier = Modifier.weight(1f)) {
            DashboardNavGraph(
                navController = bottomNavController
            )
        }

        if (shouldShowBottomBar) {
            BottomAppBar(
                modifier = Modifier
                    .fillMaxWidth(), containerColor = MaterialTheme.colorScheme.background
            ) {
                BottomNavigationBar(bottomNavController)
            }
        }
    }
}