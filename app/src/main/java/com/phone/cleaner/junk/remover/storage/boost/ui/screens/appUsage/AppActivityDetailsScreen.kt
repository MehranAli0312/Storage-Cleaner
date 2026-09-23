package com.phone.cleaner.junk.remover.storage.boost.ui.screens.appUsage

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageMetric
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermission
import com.phone.cleaner.junk.remover.storage.boost.permission.LocalAppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.permission.PermissionNoticeCard
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.applist.AppListEmptyHint
import com.phone.cleaner.junk.remover.storage.boost.ui.common.applist.AppListShimmer
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.acceptNavigationClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.popBackStackOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appUsage.components.AppUsageActivityBody
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appUsage.components.AppUsageQuickActionsDialog
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appUsage.components.toolTitleRes
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.data.openApp
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.data.openAppDetails
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.AppActivityContent
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.AppActivityViewModel
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun AppActivityDetailsScreen(
    navController: NavHostController,
    metric: AppUsageMetric,
    viewModel: AppActivityViewModel = koinViewModel { parametersOf(metric) },
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val permissionManager = LocalAppPermissionManager.current
    val permissionState by permissionManager.uiState.collectAsStateWithLifecycle()
    val content = state.content
    var peekPackage by remember { mutableStateOf<String?>(null) }

    LifecycleResumeEffect(Unit) {
        if (content is AppActivityContent.UsageAccessRequired ||
            content is AppActivityContent.NotificationAccessRequired
        ) {
            viewModel.refresh()
        }
        onPauseOrDispose { }
    }

    fun openUsageDetails(packageName: String) {
        navController.navigateOnClick(
            NavRoute.AppUsageDetailScreenRoute.createRoute(
                packageName = packageName,
                metric = metric.name,
            ),
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
    ) {
        AppBar(
            text = stringResource(metric.toolTitleRes()),
            mContainerColor = Color.Transparent,
            navItem = {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.bounceClick { navController.popBackStackOnClick() },
                )
            },
            menuItems = null,
        )

        when (content) {
            AppActivityContent.Loading -> AppListShimmer(
                modifier = Modifier.weight(1f),
            )

            AppActivityContent.UsageAccessRequired -> PermissionNoticeCard(
                permission = AppPermission.UsageAccess,
                pulseTrigger = permissionState.pulseTrigger,
                onGoClick = {
                    if (navController.acceptNavigationClick()) {
                        permissionManager.requestAttention(AppPermission.UsageAccess)
                        permissionManager.openPermissionSettings(context)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )

            AppActivityContent.NotificationAccessRequired -> PermissionNoticeCard(
                permission = AppPermission.NotificationAccess,
                pulseTrigger = permissionState.pulseTrigger,
                onGoClick = {
                    if (navController.acceptNavigationClick()) {
                        permissionManager.requestAttention(AppPermission.NotificationAccess)
                        permissionManager.openPermissionSettings(context)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )

            is AppActivityContent.Error -> AppListEmptyHint(
                message = stringResource(content.messageRes),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )

            is AppActivityContent.Ready -> AppUsageActivityBody(
                day = state.day,
                metric = metric,
                report = content.report,
                week = content.week,
                canMoveForward = state.canMoveForward,
                onDaySelected = viewModel::selectDayInWeek,
                onPreviousWeek = viewModel::previousWeek,
                onNextWeek = viewModel::nextWeek,
                onAppClick = ::openUsageDetails,
                onAppPeek = { peekPackage = it.packageName },
                modifier = Modifier.weight(1f),
            )
        }
    }

    val peekApp = (content as? AppActivityContent.Ready)
        ?.report
        ?.apps
        ?.find { it.packageName == peekPackage }
    if (peekApp != null) {
        AppUsageQuickActionsDialog(
            app = peekApp,
            metric = metric,
            onDismiss = { peekPackage = null },
            onDetails = { openUsageDetails(peekApp.packageName) },
            onOpen = { if (navController.acceptNavigationClick()) context.openApp(peekApp.packageName) },
            onAppInfo = { if (navController.acceptNavigationClick()) context.openAppDetails(peekApp.packageName) },
        )
    }
}
