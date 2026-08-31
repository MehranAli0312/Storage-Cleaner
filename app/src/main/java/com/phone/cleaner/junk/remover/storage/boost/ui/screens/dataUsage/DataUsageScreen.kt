package com.phone.cleaner.junk.remover.storage.boost.ui.screens.dataUsage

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
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.dataUsage.components.DataUsageAppRow
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.dataUsage.components.DataUsageChart
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.dataUsage.components.DataUsageFilterBar
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.dataUsage.components.DataUsageShimmer
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.DataUsageContent
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.DataUsageViewModel
import com.phone.cleaner.junk.remover.storage.boost.util.formatPreciseStorageSize
import com.phone.cleaner.junk.remover.storage.boost.util.openAppDataUsageSettings
import org.koin.androidx.compose.koinViewModel

/**
 * Per-app network usage for a chosen transport and month, read from the platform's own
 * accounting. Everything on screen comes from a real measurement; a month with no traffic
 * says so rather than drawing a shape.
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

        DataUsageFilterBar(
            networkType = state.networkType,
            period = state.period,
            onNetworkTypeSelected = viewModel::selectNetworkType,
            onPeriodSelected = viewModel::selectPeriod,
            modifier = Modifier.padding(horizontal = 10.dp),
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
                    context.openAppDataUsageSettings(packageName)
                },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun DataUsageReportContent(
    report: DataUsageReport,
    onAppClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 16.dp),
    ) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.height(30.dp))

                Text(
                    text = stringResource(R.string.data_usage_used),
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp,
                    ),
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = report.totalBytes.formatPreciseStorageSize(),
                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 20.sp),
                )

                Spacer(Modifier.height(26.dp))

                DataUsageChart(
                    dailyBytes = report.dailyBytes,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )

                Spacer(Modifier.height(22.dp))

                Text(
                    text = stringResource(R.string.data_usage_info),
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 40.dp),
                )

                Spacer(Modifier.height(22.dp))
            }
        }

        itemsIndexed(report.apps, key = { _, item -> item.app.packageName }) { index, usage ->
            DataUsageAppRow(
                usage = usage,
                peakBytes = report.peakAppBytes,
                showDivider = index < report.apps.lastIndex,
                onClick = { onAppClick(usage.app.packageName) },
                modifier = Modifier.padding(horizontal = 10.dp),
            )
        }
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
