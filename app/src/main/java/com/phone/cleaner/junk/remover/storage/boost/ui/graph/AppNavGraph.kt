package com.phone.cleaner.junk.remover.storage.boost.ui.graph

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.phone.cleaner.junk.remover.storage.boost.ui.common.addScreenWithTransitions
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.DashboardScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.language.LocalizeScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.OnboardScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.splash.SplashScreen

@Composable
fun AppNavGraph(
    navParentController: NavHostController,
    context: Context = LocalContext.current
) {
    NavHost(
        modifier = Modifier,
        navController = navParentController,
        startDestination = NavRoute.SplashScreenRoute.route
    ) {
        addSplashScreen(navParentController, this)
        addFirstSessionLanguageScreen(navParentController, this)
        addOnboardScreen(navParentController, this)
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

private fun addFirstSessionLanguageScreen(
    navParentController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(route = NavRoute.LanguageScreenRoute.route) {
        LocalizeScreen(
            navController = navParentController,
            isFirstSession = true,
        )
    }
}

private fun addOnboardScreen(
    navParentController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(route = NavRoute.OnboardScreenRoute.route) {
        OnboardScreen(navController = navParentController)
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
