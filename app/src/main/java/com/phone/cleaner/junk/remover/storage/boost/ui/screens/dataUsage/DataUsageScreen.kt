package com.phone.cleaner.junk.remover.storage.boost.ui.screens.dataUsage

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DataUsageReport
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermission
import com.phone.cleaner.junk.remover.storage.boost.permission.LocalAppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.permission.PermissionNoticeCard
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.dataUsage.components.DataUsageAppRow
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.dataUsage.components.DataUsageBreakdownHeader
import com.phone.cleaner.junk.remover.storage.boost.ui.common.chart.UsageTrendChart
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.dataUsage.components.DataUsageFilterChip
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.dataUsage.components.DataUsageFilterSheet
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.dataUsage.components.DataUsageShimmer
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.dataUsage.components.HEAVY_APP_COUNT
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.dataUsage.components.wholePercentText
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.DataUsageContent
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.DataUsageViewModel
import com.phone.cleaner.junk.remover.storage.boost.util.formatPreciseStorageSize
import com.phone.cleaner.junk.remover.storage.boost.util.openAppDataUsageSettings
import org.koin.androidx.compose.koinViewModel

/**
 * Which apps ate the period's data, ranked heaviest first.
 *
 * The list is the screen: the month's total is one line above it and the day-by-day shape is
 * collapsed underneath, because "which app should I throttle" is the question this tool is
 * opened with and a chart answers a different one.
 */
@Composable
fun DataUsageScreen(
    navController: NavHostController,
    viewModel: DataUsageViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val permissionManager = LocalAppPermissionManager.current
    val permissionState by permissionManager.uiState.collectAsStateWithLifecycle()

    var showFilterSheet by remember { mutableStateOf(false) }

    // Usage Access is granted in Settings, so the result only shows up on the way back.
    LifecycleResumeEffect(Unit) {
        if (state.content is DataUsageContent.PermissionRequired) viewModel.refresh()
        onPauseOrDispose { }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
    ) {
        AppBar(
            text = stringResource(R.string.tool_data_usage),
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

        DataUsageFilterChip(
            networkType = state.networkType,
            period = state.period,
            onClick = { showFilterSheet = true },
            modifier = Modifier.padding(start = 16.dp, top = 4.dp, bottom = 8.dp),
        )

        when (val content = state.content) {
            DataUsageContent.Loading -> DataUsageShimmer(
                modifier = Modifier.weight(1f),
            )

            DataUsageContent.PermissionRequired -> PermissionNoticeCard(
                permission = AppPermission.UsageAccess,
                pulseTrigger = permissionState.pulseTrigger,
                onGoClick = {
                    permissionManager.requestAttention(AppPermission.UsageAccess)
                    permissionManager.openPermissionSettings(context)
                },
                modifier = Modifier.fillMaxWidth(),
            )

            DataUsageContent.Empty -> DataUsageMessage(
                messageRes = R.string.data_usage_empty,
                modifier = Modifier.weight(1f),
            )

            is DataUsageContent.Error -> DataUsageMessage(
                messageRes = content.messageRes,
                modifier = Modifier.weight(1f),
            )

            is DataUsageContent.Ready -> DataUsageReportContent(
                report = content.report,
                onAppClick = { packageName ->
                    navController.navigate(
                        NavRoute.DataUsageAppScreenRoute.createRoute(packageName),
                    )
                },
                onLimitClick = { packageName ->
                    context.openAppDataUsageSettings(packageName)
                },
                modifier = Modifier.weight(1f),
            )
        }
    }

    DataUsageFilterSheet(
        visible = showFilterSheet,
        networkType = state.networkType,
        period = state.period,
        onNetworkTypeSelected = viewModel::selectNetworkType,
        onPeriodSelected = viewModel::selectPeriod,
        onDismiss = { showFilterSheet = false },
    )
}

@Composable
private fun DataUsageReportContent(
    report: DataUsageReport,
    onAppClick: (String) -> Unit,
    onLimitClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Survives a filter change so the section does not silently re-collapse under the user.
    var breakdownExpanded by rememberSaveable { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
    ) {
        item(key = "hero") {
            DataUsageHero(report = report)
            Spacer(Modifier.height(18.dp))
        }

        itemsIndexed(report.apps, key = { _, item -> item.app.packageName }) { index, usage ->
            DataUsageAppRow(
                usage = usage,
                totalBytes = report.totalBytes,
                // Ranked heaviest first, so the badge is simply the head of the list — and
                // only where there is real traffic behind it.
                isHeavy = index < HEAVY_APP_COUNT && usage.bytes > 0L,
                showDivider = index < report.apps.lastIndex,
                onClick = { onAppClick(usage.app.packageName) },
                onLimitClick = { onLimitClick(usage.app.packageName) },
            )
        }

        item(key = "breakdown") {
            Spacer(Modifier.height(10.dp))

            DataUsageBreakdownHeader(
                expanded = breakdownExpanded,
                onToggle = { breakdownExpanded = !breakdownExpanded },
            )

            AnimatedVisibility(visible = breakdownExpanded) {
                UsageTrendChart(
                    values = report.dailyBytes,
                    slotLabels = dayOfMonthLabels(report.dailyBytes.size),
                    formatAxis = { bytes -> bytes.formatPreciseStorageSize() },
                    modifier = Modifier.padding(
                        start = 6.dp,
                        end = 6.dp,
                        top = 8.dp,
                        bottom = 8.dp,
                    ),
                )
            }
        }
    }
}

/**
 * First, middle and last day of the month, as the design marks them.
 *
 * The chart spaces its labels evenly across the plot, so the days in between are blanks
 * rather than missing entries — naming all thirty-one is unreadable at this width.
 */
private fun dayOfMonthLabels(days: Int): List<String> {
    if (days <= 0) return emptyList()

    val middle = (days + 1) / 2
    return List(days) { index ->
        when (val day = index + 1) {
            1, middle, days -> day.toString()
            else -> ""
        }
    }
}

/** The period's total, and how much of it the listed apps actually account for. */
@Composable
private fun DataUsageHero(report: DataUsageReport) {
    val appBytes = remember(report.apps) { report.apps.sumOf { it.bytes } }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = report.totalBytes.formatPreciseStorageSize(),
            style = MaterialTheme.typography.titleSmall.copy(
                fontSize = 26.sp,
                color = MaterialTheme.colorScheme.onBackground,
            ),
        )

        Text(
            text = stringResource(
                R.string.data_usage_hero_insight,
                report.apps.size,
                wholePercentText(bytes = appBytes, totalBytes = report.totalBytes),
            ),
            style = MaterialTheme.typography.labelMedium.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
            ),
        )
    }
}

@Composable
private fun DataUsageMessage(
    messageRes: Int,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(messageRes),
            style = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 32.dp),
        )
    }
}
