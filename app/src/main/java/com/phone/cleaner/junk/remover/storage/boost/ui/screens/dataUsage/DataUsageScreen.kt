package com.phone.cleaner.junk.remover.storage.boost.ui.screens.dataUsage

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
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.data.openApp
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.data.openAppDetails
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.dataUsage.components.DataUsageFilterChip
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.dataUsage.components.DataUsageFilterSheet
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.dataUsage.components.DataUsageQuickActionsDialog
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.dataUsage.components.DataUsageReportContent
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.dataUsage.components.isHeavy
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.dataUsage.components.labelRes
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.DataUsageContent
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.DataUsageViewModel
import com.phone.cleaner.junk.remover.storage.boost.util.openAppDataUsageSettings
import org.koin.androidx.compose.koinViewModel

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
    var peekPackage by remember { mutableStateOf<String?>(null) }

    LifecycleResumeEffect(Unit) {
        if (state.content is DataUsageContent.PermissionRequired) viewModel.refresh()
        onPauseOrDispose { }
    }

    fun openDetails(packageName: String) {
        navController.navigateOnClick(NavRoute.DataUsageAppScreenRoute.createRoute(packageName))
    }

    fun openLimit(packageName: String) {
        if (navController.acceptNavigationClick()) context.openAppDataUsageSettings(packageName)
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
                    modifier = Modifier.bounceClick { navController.popBackStackOnClick() },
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
            DataUsageContent.Loading -> AppListShimmer(
                modifier = Modifier.weight(1f),
            )

            DataUsageContent.PermissionRequired -> PermissionNoticeCard(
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

            DataUsageContent.Empty -> AppListEmptyHint(
                message = stringResource(R.string.data_usage_empty),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )

            is DataUsageContent.Error -> AppListEmptyHint(
                message = stringResource(content.messageRes),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )

            is DataUsageContent.Ready -> DataUsageReportContent(
                report = content.report,
                periodLabel = stringResource(
                    R.string.data_usage_filter_label,
                    stringResource(state.period.labelRes()),
                    stringResource(state.networkType.labelRes()),
                ),
                onAppClick = ::openDetails,
                onLimitClick = ::openLimit,
                onAppPeek = { peekPackage = it.app.packageName },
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

    val report = (state.content as? DataUsageContent.Ready)?.report
    val peekIndex = report?.apps?.indexOfFirst { it.app.packageName == peekPackage } ?: -1
    if (report != null && peekIndex >= 0) {
        val usage = report.apps[peekIndex]
        DataUsageQuickActionsDialog(
            usage = usage,
            totalBytes = report.totalBytes,
            isHeavy = usage.isHeavy(peekIndex),
            onDismiss = { peekPackage = null },
            onDetails = { openDetails(usage.app.packageName) },
            onLimit = { openLimit(usage.app.packageName) },
            onOpen = { if (navController.acceptNavigationClick()) context.openApp(usage.app.packageName) },
            onAppInfo = { if (navController.acceptNavigationClick()) context.openAppDetails(usage.app.packageName) },
        )
    }
}
