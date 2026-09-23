package com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner

import android.os.Environment
import android.os.StatFs
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateSet
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermission
import com.phone.cleaner.junk.remover.storage.boost.permission.LocalAppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.acceptNavigationClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateToSuccess
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.popBackStackOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.components.AppManagerLayout
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.components.AppQuickActionsDialog
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.components.AppUninstallQueueSheet
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.data.appItems
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.data.openApp
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.data.openAppDetails
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.data.uninstallIntent
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.models.AppManagerTab
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.models.AppUsageBucket
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.models.usageBucket
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.AppsViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun AppCleanerScreen(
    navController: NavHostController,
    vm: AppsViewModel = koinViewModel(),
) {
    val context = LocalContext.current
    val permissionManager = LocalAppPermissionManager.current
    val permissionUiState by permissionManager.uiState.collectAsStateWithLifecycle()
    val hasUsageAccess = permissionUiState.isGranted(AppPermission.UsageAccess)
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner, permissionManager) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                permissionManager.refresh()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        permissionManager.refresh()
    }

    LaunchedEffect(hasUsageAccess) {
        vm.loadUserInstalledApps()
    }

    LaunchedEffect(Unit) {
        if (!hasUsageAccess) {
            permissionManager.requestAttention(AppPermission.UsageAccess)
        }
    }

    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val uninstallQueue by vm.uninstallQueue.collectAsStateWithLifecycle()
    val totalDeviceBytes = remember {
        runCatching { StatFs(Environment.getDataDirectory().path).totalBytes }.getOrDefault(0L)
    }
    var tab by rememberSaveable { mutableStateOf(AppManagerTab.LARGEST) }
    val selectedPackages = remember { SnapshotStateSet<String>() }
    var peekPackage by rememberSaveable { mutableStateOf<String?>(null) }

    val onUninstallFinished: (Int, Long) -> Unit = { removedCount, freedBytes ->
        selectedPackages.clear()
        if (removedCount > 0) {
            navController.navigateToSuccess(
                deletedCount = removedCount,
                freedBytes = freedBytes,
                callerRoute = NavRoute.AppCleanerScreenRoute.route,
            )
        }
    }

    val uninstallLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) {
        vm.onUninstallResult(onUninstallFinished)
    }

    LaunchedEffect(uninstallQueue) {
        val queue = uninstallQueue ?: return@LaunchedEffect
        val app = queue.current ?: return@LaunchedEffect
        if (queue.isAwaitingResult) return@LaunchedEffect
        vm.onUninstallLaunched()
        runCatching { uninstallLauncher.launch(uninstallIntent(app.packageName)) }
            .onFailure { vm.onUninstallResult(onUninstallFinished) }
    }

    BackHandler(enabled = selectedPackages.isNotEmpty()) {
        selectedPackages.clear()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AppManagerLayout(
            uiState = uiState,
            tab = tab,
            selectedPackages = selectedPackages,
            totalDeviceBytes = totalDeviceBytes,
            onTabSelected = { tab = it },
            onBack = { navController.popBackStackOnClick() },
            onAllowUsageAccess = {
                if (navController.acceptNavigationClick()) {
                    permissionManager.openPermissionSettings(context)
                }
            },
            onPeek = { peekPackage = it.packageName },
            onUninstall = { apps ->
                if (navController.acceptNavigationClick()) vm.startUninstall(apps)
            },
        )

        uninstallQueue?.takeIf { it.apps.size > 1 }?.let { queue ->
            AppUninstallQueueSheet(
                queue = queue,
                onStopAfterCurrent = vm::stopAfterCurrent,
            )
        }
    }

    val peekApp = peekPackage?.let { packageName ->
        uiState.appItems().find { it.packageName == packageName }
    }
    if (peekApp != null) {
        AppQuickActionsDialog(
            app = peekApp,
            isUnused = peekApp.usageBucket(System.currentTimeMillis()) == AppUsageBucket.UNUSED,
            isSelected = peekApp.packageName in selectedPackages,
            onDismiss = { peekPackage = null },
            onOpen = {
                peekPackage = null
                context.openApp(peekApp.packageName)
            },
            onAppInfo = {
                peekPackage = null
                context.openAppDetails(peekApp.packageName)
            },
            onToggleSelect = {
                peekPackage = null
                if (!selectedPackages.remove(peekApp.packageName)) selectedPackages.add(peekApp.packageName)
            },
            onUninstall = {
                peekPackage = null
                vm.startUninstall(listOf(peekApp))
            },
        )
    }
}
