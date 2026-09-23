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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.phone.cleaner.junk.remover.storage.boost.ui.common.applist.AppListEmptyHint
import com.phone.cleaner.junk.remover.storage.boost.ui.common.applist.AppListShimmer
import com.phone.cleaner.junk.remover.storage.boost.ui.common.applist.AppPressHoldTip
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.acceptNavigationClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.popBackStackOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.data.openApp
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.batteryusage.components.BatteryDrainHero
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.batteryusage.components.BatteryDrainQuickActionsDialog
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.batteryusage.components.batteryDrainSections
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.batteryusage.components.usageDayText
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.batteryusage.model.BatteryDrainSeverity
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.batteryusage.model.drainSeverity
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.batteryusage.model.groupedByDrain
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.BatteryUsageContent
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.BatteryUsageViewModel
import org.koin.androidx.compose.koinViewModel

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
    var peekPackage by remember { mutableStateOf<String?>(null) }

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

    fun openAppSettings(packageName: String) {
        runCatching {
            context.startActivity(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", packageName, null)
                },
            )
        }
    }

    fun openHibernate(packageName: String) {
        navController.navigate(NavRoute.ProcessManagerScreenRoute.createRoute(packageName))
    }

    fun openAppAction(packageName: String, severity: BatteryDrainSeverity) {
        if (navController.acceptNavigationClick()) {
            if (severity == BatteryDrainSeverity.Heavy) {
                openHibernate(packageName)
            } else {
                openAppSettings(packageName)
            }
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
                    modifier = Modifier.bounceClick { navController.popBackStackOnClick() },
                )
            },
            menuItems = {},
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
        ) {
            item(key = "day-picker") {
                UsageDateSelector(
                    label = usageDayText(state.day),
                    canMoveForward = state.canMoveForward,
                    onPrevious = vm::selectPreviousDay,
                    onNext = vm::selectNextDay,
                )
                Spacer(Modifier.height(14.dp))
            }

            if (content is BatteryUsageContent.Ready || content is BatteryUsageContent.Empty) {
                item(key = "hero") {
                    BatteryDrainHero(
                        screenOnTimeMs = usage?.screenOnTimeMs ?: 0L,
                        daySpanMs = state.daySpanMs,
                    )
                    Spacer(Modifier.height(16.dp))
                }
            }

            when (content) {
                BatteryUsageContent.Loading -> item(key = "loading") {
                    AppListShimmer(contentPadding = PaddingValues(0.dp))
                }

                BatteryUsageContent.PermissionRequired -> item(key = "permission") {
                    PermissionNoticeCard(
                        permission = AppPermission.UsageAccess,
                        pulseTrigger = permissionState.pulseTrigger,
                        onGoClick = {
                            if (navController.acceptNavigationClick()) {
                                permissionManager.requestAttention(AppPermission.UsageAccess)
                                permissionManager.openPermissionSettings(
                                    context,
                                    AppPermission.UsageAccess,
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                BatteryUsageContent.Empty -> item(key = "empty") {
                    AppListEmptyHint(message = stringResource(R.string.battery_usage_no_apps))
                }

                is BatteryUsageContent.Error -> item(key = "error") {
                    AppListEmptyHint(message = stringResource(content.messageRes))
                }

                is BatteryUsageContent.Ready -> {
                    item(key = "press-hold-tip") {
                        AppPressHoldTip(modifier = Modifier.padding(bottom = 14.dp))
                    }
                    batteryDrainSections(
                        groups = drainGroups,
                        onAppClick = { app, severity -> openAppAction(app.packageName, severity) },
                        onAppPeek = { app -> peekPackage = app.packageName },
                    )
                }
            }
        }
    }

    val peekApp = peekPackage?.let { packageName -> usage?.apps?.find { it.packageName == packageName } }
    if (peekApp != null) {
        BatteryDrainQuickActionsDialog(
            app = peekApp,
            severity = peekApp.drainSeverity(),
            onDismiss = { peekPackage = null },
            onOpen = { if (navController.acceptNavigationClick()) context.openApp(peekApp.packageName) },
            onAppInfo = { if (navController.acceptNavigationClick()) openAppSettings(peekApp.packageName) },
            onHibernate = { if (navController.acceptNavigationClick()) openHibernate(peekApp.packageName) },
        )
    }
}
