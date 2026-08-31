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
import androidx.compose.ui.Alignment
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
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appUsage.components.AppUsageFilterChip
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appUsage.components.AppUsageMessage
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appUsage.components.chipWidth
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appUsage.components.labelRes
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.AppActivityContent
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.AppActivityViewModel
import org.koin.androidx.compose.koinViewModel

/**
 * Every app the device used on one day, ranked by screen time, notifications received or
 * times opened. The filter picks which of the three the whole screen is reading.
 */
@Composable
fun AppActivityDetailsScreen(
    navController: NavHostController,
    viewModel: AppActivityViewModel = koinViewModel(),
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
            text = stringResource(R.string.app_usage_details_title),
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

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppUsageFilterChip(
                labelRes = state.metric.labelRes(),
                width = state.metric.chipWidth(),
                menuWidth = 190.dp,
                options = AppUsageMetric.entries,
                selected = state.metric,
                optionLabel = { it.labelRes() },
                onSelect = viewModel::selectMetric,
            )

            if (content is AppActivityContent.Ready) {
                AppUsageCountLabel(count = content.report.appsRankedBy(state.metric).size)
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
                metric = state.metric,
                report = content.report,
                week = content.week,
                canMoveForward = state.canMoveForward,
                onPreviousDay = viewModel::previousDay,
                onNextDay = viewModel::nextDay,
                onAppClick = { packageName ->
                    navController.navigate(
                        NavRoute.AppUsageDetailScreenRoute.createRoute(
                            packageName = packageName,
                            metric = state.metric.name,
                        ),
                    )
                },
                modifier = Modifier.weight(1f),
            )
        }
    }
}
