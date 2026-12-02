package com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.SnapshotStateSet
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.acceptNavigationClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.popBackStackOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.components.AppManagerLayout
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.components.AppUninstallQueueSheet
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.data.uninstallIntent
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.AppsViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun AppCleanerScreen(
    navController: NavHostController,
    vm: AppsViewModel = koinViewModel(),
) {
    LaunchedEffect(Unit) { vm.loadUserInstalledApps() }

    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val uninstallQueue by vm.uninstallQueue.collectAsStateWithLifecycle()
    val selectedPackages = remember { SnapshotStateSet<String>() }
    val onUninstallFinished = {
        selectedPackages.clear()
        vm.loadUserInstalledApps(force = true)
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
            selectedPackages = selectedPackages,
            onBack = { navController.popBackStackOnClick() },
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
}
