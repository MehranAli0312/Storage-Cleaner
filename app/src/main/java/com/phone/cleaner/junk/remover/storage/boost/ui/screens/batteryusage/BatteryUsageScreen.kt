package com.phone.cleaner.junk.remover.storage.boost.ui.screens.batteryusage

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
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
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.batteryusage.components.BatteryUsageAppList
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.batteryusage.components.BatteryUsageChart
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.batteryusage.components.BatteryUsageHeader
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.batteryusage.components.BatteryUsageMessage
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.batteryusage.components.BatteryUsageShimmer
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.batteryusage.components.usageDayText
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.BatteryUsageContent
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.BatteryUsageViewModel
import com.phone.cleaner.junk.remover.storage.boost.util.usage.HOURS_PER_DAY
import org.koin.androidx.compose.koinViewModel

/**
 * Battery Usage: live battery header, hourly screen-on chart, day picker and the per-app
 * foreground breakdown. Every branch of the content state renders below the chrome so the
 * header stays stable while a day reloads.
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

        Spacer(Modifier.height(16.dp))

        BatteryUsageHeader(
            battery = state.battery,
            screenOnTimeMs = usage?.screenOnTimeMs ?: 0L,
        )

        Spacer(Modifier.height(22.dp))

        BatteryUsageChart(
            hourlyScreenOn = usage?.hourlyScreenOn ?: List(HOURS_PER_DAY) { 0f },
            modifier = Modifier.padding(horizontal = 10.dp),
        )

        Spacer(Modifier.height(20.dp))

        UsageDateSelector(
            label = usageDayText(state.day),
            canMoveForward = state.canMoveForward,
            onPrevious = vm::selectPreviousDay,
            onNext = vm::selectNextDay,
        )

        Spacer(Modifier.height(20.dp))

        when (val content = state.content) {
            BatteryUsageContent.Loading -> BatteryUsageShimmer(
                modifier = Modifier.weight(1f),
            )

            BatteryUsageContent.PermissionRequired -> PermissionNoticeCard(
                permission = AppPermission.UsageAccess,
                pulseTrigger = permissionState.pulseTrigger,
                onGoClick = {
                    permissionManager.requestAttention(AppPermission.UsageAccess)
                    permissionManager.openPermissionSettings(context, AppPermission.UsageAccess)
                },
                modifier = Modifier.fillMaxWidth(),
            )

            BatteryUsageContent.Empty -> BatteryUsageMessage(
                messageRes = R.string.battery_usage_no_apps,
                modifier = Modifier.weight(1f),
            )

            is BatteryUsageContent.Error -> BatteryUsageMessage(
                messageRes = content.messageRes,
                modifier = Modifier.weight(1f),
            )

            is BatteryUsageContent.Ready -> BatteryUsageAppList(
                apps = content.usage.apps,
                onAppClick = { packageName ->
                    runCatching {
                        context.startActivity(
                            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = Uri.fromParts("package", packageName, null)
                            },
                        )
                    }
                },
                modifier = Modifier.weight(1f),
            )
        }
    }
}
