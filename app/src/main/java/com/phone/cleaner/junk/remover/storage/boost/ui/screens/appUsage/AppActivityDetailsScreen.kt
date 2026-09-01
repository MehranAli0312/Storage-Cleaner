package com.phone.cleaner.junk.remover.storage.boost.ui.screens.appUsage

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appUsage.components.AppUsageActivityBody
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appUsage.components.AppUsageActivityShimmer
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appUsage.components.AppUsageCountLabel
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appUsage.components.AppUsageMessage
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appUsage.components.toolTitleRes
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.AppActivityContent
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.AppActivityViewModel
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * Every app the device used on one day, ranked by [metric].
 *
 * This is the first screen of both usage tools — Screen time and Notification stats are the
 * same list reading a different figure. The metric is fixed by whichever tool opened it, so
 * there is no picker: the answer the user came for is the one already on screen.
 */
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

    // Both permissions are granted in Settings, so a grant only shows up on the way back.
    LifecycleResumeEffect(Unit) {
        if (content is AppActivityContent.UsageAccessRequired ||
            content is AppActivityContent.NotificationAccessRequired
        ) {
            viewModel.refresh()
        }
        onPauseOrDispose { }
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
                    modifier = Modifier.bounceClick { navController.popBackStack() },
                )
            },
            menuItems = null,
        )

        if (content is AppActivityContent.Ready) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.End,
            ) {
                AppUsageCountLabel(count = content.report.appsRankedBy(metric).size)
            }
        }

        when (content) {
            AppActivityContent.Loading -> AppUsageActivityShimmer(
                modifier = Modifier.weight(1f),
            )

            AppActivityContent.UsageAccessRequired -> PermissionNoticeCard(
                permission = AppPermission.UsageAccess,
                pulseTrigger = permissionState.pulseTrigger,
                onGoClick = {
                    permissionManager.requestAttention(AppPermission.UsageAccess)
                    permissionManager.openPermissionSettings(context)
                },
                modifier = Modifier.fillMaxWidth(),
            )

            AppActivityContent.NotificationAccessRequired -> PermissionNoticeCard(
                permission = AppPermission.NotificationAccess,
                pulseTrigger = permissionState.pulseTrigger,
                onGoClick = {
                    permissionManager.requestAttention(AppPermission.NotificationAccess)
                    permissionManager.openPermissionSettings(context)
                },
                modifier = Modifier.fillMaxWidth(),
            )

            is AppActivityContent.Error -> AppUsageMessage(
                messageRes = content.messageRes,
                modifier = Modifier.weight(1f),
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
                onAppClick = { packageName ->
                    navController.navigate(
                        NavRoute.AppUsageDetailScreenRoute.createRoute(
                            packageName = packageName,
                            metric = metric.name,
                        ),
                    )
                },
                modifier = Modifier.weight(1f),
            )
        }
    }
}
