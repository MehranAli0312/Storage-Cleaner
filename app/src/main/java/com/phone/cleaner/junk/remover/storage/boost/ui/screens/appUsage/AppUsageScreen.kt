package com.phone.cleaner.junk.remover.storage.boost.ui.screens.appUsage

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermission
import com.phone.cleaner.junk.remover.storage.boost.permission.LocalAppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.permission.PermissionNoticeCard
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appUsage.components.AppUsageMessage
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appUsage.components.AppUsageOverviewCard
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appUsage.components.AppUsageOverviewShimmer
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appUsage.components.AppUsageSummaryCards
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.AppUsageOverviewContent
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.AppUsageViewModel
import org.koin.androidx.compose.koinViewModel

/**
 * What today looked like: which apps held the screen, how often the phone was unlocked,
 * and how many notifications arrived.
 */
@Composable
fun AppUsageScreen(
    navController: NavHostController,
    viewModel: AppUsageViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val permissionManager = LocalAppPermissionManager.current
    val permissionState by permissionManager.uiState.collectAsStateWithLifecycle()

    // Both permissions are granted in Settings and today keeps moving, so the figures are
    // read again on the way back rather than left as they were when the screen opened.
    LifecycleResumeEffect(Unit) {
        viewModel.refresh()
        onPauseOrDispose { }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            // The cards are white, so the page behind them is the tinted one the rest of
            // the app uses to separate cards from their background.
            .background(AppTheme.extendedColors.mutedBackground)
            .navigationBarsPadding(),
    ) {
        AppBar(
            text = stringResource(R.string.tool_app_usage),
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

        when (val content = state.content) {
            AppUsageOverviewContent.Loading -> AppUsageOverviewShimmer(
                modifier = Modifier.padding(top = 10.dp),
            )

            AppUsageOverviewContent.PermissionRequired -> PermissionNoticeCard(
                permission = AppPermission.UsageAccess,
                pulseTrigger = permissionState.pulseTrigger,
                onGoClick = {
                    permissionManager.requestAttention(AppPermission.UsageAccess)
                    permissionManager.openPermissionSettings(context)
                },
                modifier = Modifier.fillMaxWidth(),
            )

            AppUsageOverviewContent.Empty -> AppUsageMessage(
                messageRes = R.string.app_usage_empty_today,
                modifier = Modifier.weight(1f),
            )

            is AppUsageOverviewContent.Error -> AppUsageMessage(
                messageRes = content.messageRes,
                modifier = Modifier.weight(1f),
            )

            is AppUsageOverviewContent.Ready -> Column(
                modifier = Modifier
                    .weight(1f)
                    // The ring and the two cards are a fixed height that a short screen
                    // would otherwise clip.
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 10.dp),
            ) {
                AppUsageOverviewCard(
                    report = content.report,
                    onViewDetails = {
                        navController.navigate(NavRoute.AppActivityDetailsScreenRoute.route)
                    },
                )

                Spacer(Modifier.height(10.dp))

                AppUsageSummaryCards(
                    unlocks = content.report.totals.unlockCount,
                    notifications = content.report.totals.measure.notificationCount
                        .takeIf { state.isNotificationAccessGranted },
                )
            }
        }
    }
}
