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
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageBreakdown
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageMetric
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermission
import com.phone.cleaner.junk.remover.storage.boost.permission.LocalAppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.permission.PermissionNoticeCard
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appUsage.components.AppUsageActivityShimmer
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appUsage.components.AppUsageDetailBody
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appUsage.components.AppUsageFilterChip
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appUsage.components.AppUsageMessage
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appUsage.components.chipWidth
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appUsage.components.labelRes
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.AppUsageDetailContent
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.AppUsageDetailViewModel
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * One app, read through the metric the list was ranked on.
 *
 * The metric chip is shown but not openable: it names what the figures mean, and changing
 * it here would answer a different question than the one the user tapped through with.
 * The daily/hourly chip is this screen's own, and only exists here.
 */
@Composable
fun AppUsageDetailScreen(
    navController: NavHostController,
    packageName: String,
    metric: AppUsageMetric,
    viewModel: AppUsageDetailViewModel = koinViewModel {
        parametersOf(packageName, metric)
    },
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val permissionManager = LocalAppPermissionManager.current
    val permissionState by permissionManager.uiState.collectAsStateWithLifecycle()
    val content = state.content

    LifecycleResumeEffect(Unit) {
        if (content is AppUsageDetailContent.UsageAccessRequired ||
            content is AppUsageDetailContent.NotificationAccessRequired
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
            text = state.appName.ifBlank { state.packageName },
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
                options = listOf(state.metric),
                selected = state.metric,
                optionLabel = { it.labelRes() },
                onSelect = { },
                enabled = false,
            )

            AppUsageFilterChip(
                labelRes = state.breakdown.labelRes(),
                width = 73.dp,
                menuWidth = 130.dp,
                options = AppUsageBreakdown.entries,
                selected = state.breakdown,
                optionLabel = { it.labelRes() },
                onSelect = viewModel::selectBreakdown,
            )
        }

        when (content) {
            AppUsageDetailContent.Loading -> AppUsageActivityShimmer(
                modifier = Modifier.weight(1f),
                showRows = false,
            )

            AppUsageDetailContent.UsageAccessRequired -> PermissionNoticeCard(
                permission = AppPermission.UsageAccess,
                pulseTrigger = permissionState.pulseTrigger,
                onGoClick = {
                    permissionManager.requestAttention(AppPermission.UsageAccess)
                    permissionManager.openPermissionSettings(context)
                },
                modifier = Modifier.fillMaxWidth(),
            )

            AppUsageDetailContent.NotificationAccessRequired -> PermissionNoticeCard(
                permission = AppPermission.NotificationAccess,
                pulseTrigger = permissionState.pulseTrigger,
                onGoClick = {
                    permissionManager.requestAttention(AppPermission.NotificationAccess)
                    permissionManager.openPermissionSettings(context)
                },
                modifier = Modifier.fillMaxWidth(),
            )

            is AppUsageDetailContent.Error -> AppUsageMessage(
                messageRes = content.messageRes,
                modifier = Modifier.weight(1f),
            )

            is AppUsageDetailContent.Ready -> AppUsageDetailBody(
                series = content.series,
                day = state.day,
                metric = state.metric,
                breakdown = state.breakdown,
                canMoveForward = state.canMoveForward,
                onPreviousDay = viewModel::previousDay,
                onNextDay = viewModel::nextDay,
                modifier = Modifier.weight(1f),
            )
        }
    }
}
