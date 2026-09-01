package com.phone.cleaner.junk.remover.storage.boost.ui.screens.batteryusage

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermission
import com.phone.cleaner.junk.remover.storage.boost.permission.LocalAppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.permission.PermissionNoticeCard
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.UsageDateSelector
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.batteryusage.components.BatteryDrainRibbon
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.batteryusage.components.BatteryDrainRibbonShimmer
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.batteryusage.components.BatteryUsageMessage
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.batteryusage.components.BatteryUsageShimmer
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.batteryusage.components.batteryDrainSections
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.batteryusage.components.usageDayText
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.batteryusage.model.BatteryDrainSeverity
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.batteryusage.model.groupedByDrain
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.BatteryUsageContent
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.BatteryUsageViewModel
import org.koin.androidx.compose.koinViewModel

/**
 * Battery Drain: which apps drained the day, banded by how hard, with the live battery strip
 * and the day picker above them and the day's ribbon and battery habits below.
 *
 * Everything below the app bar shares one scroll, and the strip and the picker are the first
 * two rows of it, so they stay put while a day reloads underneath.
 */
@Composable
fun BatteryUsageScreen(
    navController: NavHostController,
    vm: BatteryUsageViewModel = koinViewModel(),
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val permissionManager = LocalAppPermissionManager.current
    val permissionState by permissionManager.uiState.collectAsStateWithLifecycle()
    val state by vm.uiState.collectAsStateWithLifecycle()
    val content = state.content
    val usage = state.usage

    // Usage Access is granted outside the app, so the day is reloaded on every return.
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                permissionManager.refresh()
                vm.refresh()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val drainGroups = remember(usage) { usage?.apps.orEmpty().groupedByDrain() }

    // Heavy drainers are the only ones worth stopping, so they lead into Hibernate Apps with
    // the app pre-selected; the rest keep the plain hand-off to their own settings page.
    fun openAppAction(packageName: String, severity: BatteryDrainSeverity) {
        if (severity == BatteryDrainSeverity.Heavy) {
            navController.navigate(NavRoute.ProcessManagerScreenRoute.createRoute(packageName))
            return
        }
        runCatching {
            context.startActivity(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", packageName, null)
                },
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
    ) {
        AppBar(
            text = stringResource(R.string.battery_usage),
            navItem = {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.bounceClick { navController.popBackStack() },
                )
            },
            menuItems = {},
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        ) {
            // The ribbon belongs to states that have a day to describe, plus the load that
            // is about to have one: its placeholder holds the space so the day picker below
            // does not jump down the moment the read finishes.
            val showsRibbon = content is BatteryUsageContent.Ready ||
                content is BatteryUsageContent.Empty ||
                content is BatteryUsageContent.Loading

            if (showsRibbon) {
                item(key = "ribbon") {
                    if (content is BatteryUsageContent.Loading) {
                        BatteryDrainRibbonShimmer()
                    } else {
                        BatteryDrainRibbon(
                            screenOnTimeMs = usage?.screenOnTimeMs ?: 0L,
                            daySpanMs = state.daySpanMs,
                        )
                    }
                    Spacer(Modifier.height(18.dp))
                }
            }

            item(key = "day-picker") {
                UsageDateSelector(
                    label = usageDayText(state.day),
                    canMoveForward = state.canMoveForward,
                    onPrevious = vm::selectPreviousDay,
                    onNext = vm::selectNextDay,
                )
                Spacer(Modifier.height(18.dp))
            }

            when (content) {
                BatteryUsageContent.Loading -> item(key = "loading") {
                    BatteryUsageShimmer()
                }

                BatteryUsageContent.PermissionRequired -> item(key = "permission") {
                    PermissionNoticeCard(
                        permission = AppPermission.UsageAccess,
                        pulseTrigger = permissionState.pulseTrigger,
                        onGoClick = {
                            permissionManager.requestAttention(AppPermission.UsageAccess)
                            permissionManager.openPermissionSettings(
                                context,
                                AppPermission.UsageAccess,
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                BatteryUsageContent.Empty -> item(key = "empty") {
                    BatteryUsageMessage(messageRes = R.string.battery_usage_no_apps)
                }

                is BatteryUsageContent.Error -> item(key = "error") {
                    BatteryUsageMessage(messageRes = content.messageRes)
                }

                is BatteryUsageContent.Ready -> batteryDrainSections(
                    groups = drainGroups,
                    onAppClick = { app, severity -> openAppAction(app.packageName, severity) },
                )
            }
        }
    }
}
