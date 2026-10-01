package com.phone.cleaner.junk.remover.storage.boost.ui.graph

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.phone.cleaner.junk.remover.storage.boost.ads.rememberMissedSplashAd
import com.phone.cleaner.junk.remover.storage.boost.analytics.AnalyticsScreen
import com.phone.cleaner.junk.remover.storage.boost.analytics.AppAnalytics
import com.phone.cleaner.junk.remover.storage.boost.permission.storage.StoragePermissionScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.common.addScreenWithTransitions
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.DashboardScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.language.LocalizeScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.OnboardScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.pro.ProScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.splash.SplashScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.splash.goToHome

@Composable
fun AppNavGraph(
    navParentController: NavHostController,
    context: Context = LocalContext.current
) {
    DisposableEffect(navParentController) {
        val listener = NavController.OnDestinationChangedListener { _, destination, _ ->
            AnalyticsScreen.fromRoute(destination.route)
                ?.takeIf { it != AnalyticsScreen.SPLASH }
                ?.let(AppAnalytics::screen)
        }
        navParentController.addOnDestinationChangedListener(listener)
        onDispose { navParentController.removeOnDestinationChangedListener(listener) }
    }

    NavHost(
        modifier = Modifier,
        navController = navParentController,
        startDestination = NavRoute.SplashScreenRoute.route
    ) {
        addSplashScreen(navParentController, this)
        addFirstSessionLanguageScreen(navParentController, this)
        addOnboardScreen(navParentController, this)
        addStoragePermissionScreen(navParentController, this)
        addSplashProScreen(navParentController, this)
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

private fun addStoragePermissionScreen(
    navParentController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(route = NavRoute.StoragePermissionScreenRoute.route) {
        StoragePermissionScreen(navController = navParentController)
    }
}

private fun addSplashProScreen(
    navParentController: NavHostController, navGraphBuilder: NavGraphBuilder
) {
    navGraphBuilder.addScreenWithTransitions(route = NavRoute.SplashProScreenRoute.route) {
        val missedSplashAd = rememberMissedSplashAd()
        ProScreen(
            navController = navParentController,
            onClose = { missedSplashAd.showThen { goToHome(navParentController) } },
            onPurchased = {
                missedSplashAd.clear()
                goToHome(navParentController)
            },
        )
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
