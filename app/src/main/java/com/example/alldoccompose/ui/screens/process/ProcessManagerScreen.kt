package com.example.alldoccompose.ui.screens.process

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateSet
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
import com.example.alldoccompose.R
import com.example.alldoccompose.domain.models.AppInfo
import com.example.alldoccompose.permission.AppPermission
import com.example.alldoccompose.permission.LocalAppPermissionManager
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.AppButton
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.graph.NavRoute
import com.example.alldoccompose.ui.screens.appcleaner.components.UsageAccessRequiredHint
import com.example.alldoccompose.ui.screens.process.components.ProcessManagerAppList
import com.example.alldoccompose.ui.screens.process.components.ProcessManagerAutomaticModeBar
import com.example.alldoccompose.ui.screens.process.components.ProcessManagerEmptyHint
import com.example.alldoccompose.ui.screens.process.components.ProcessManagerListShimmer
import com.example.alldoccompose.ui.screens.process.components.ProcessManagerProceedDialog
import com.example.alldoccompose.ui.screens.process.components.ProcessManagerPropertiesSheet
import com.example.alldoccompose.ui.screens.process.components.ProcessManagerSelectAllBar
import com.example.alldoccompose.ui.screens.process.data.ProcessManagerAccessibility
import com.example.alldoccompose.ui.screens.process.data.ProcessManagerAppActions
import com.example.alldoccompose.ui.screens.process.data.ProcessManagerPropertyAction
import com.example.alldoccompose.ui.screens.process.data.ProcessManagerSession
import com.example.alldoccompose.ui.vm.ProcessManagerViewModel
import com.example.common.showToast
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@Composable
fun ProcessManagerScreen(
    navController: NavHostController,
    vm: ProcessManagerViewModel = koinViewModel(),
) {
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val permissionManager = LocalAppPermissionManager.current
    val permissionUiState by permissionManager.uiState.collectAsStateWithLifecycle()
    val hasUsageAccess = permissionUiState.isGranted(AppPermission.UsageAccess)

    val selectedPackages = remember { SnapshotStateSet<String>() }
    var automaticMode by remember { mutableStateOf(false) }
    var pendingAutomaticMode by remember { mutableStateOf(false) }
    var didInitialSelect by remember { mutableStateOf(false) }
    var propertiesApp by remember { mutableStateOf<AppInfo?>(null) }
    var showStopDialog by remember { mutableStateOf(false) }

    val selectableApps = uiState.selectableApps

    // Toast text is resolved here so the callbacks below stay outside the composition.
    val accessibilityToast = stringResource(R.string.enable_accessibility_for_auto)
    val selectAppsToast = stringResource(R.string.select_apps_to_stop)

    LaunchedEffect(Unit) { permissionManager.refresh() }

    LaunchedEffect(hasUsageAccess) {
        if (hasUsageAccess) {
            vm.loadApps()
        } else {
            permissionManager.requestAttention(AppPermission.UsageAccess)
        }
    }

    LaunchedEffect(selectableApps, uiState.isLoading) {
        val valid = selectableApps.map { it.packageName }.toHashSet()
        selectedPackages.retainAll(valid)
        if (!didInitialSelect && !uiState.isLoading && valid.isNotEmpty()) {
            selectedPackages.addAll(valid)
            didInitialSelect = true
        }
    }

    val selectedCount = selectedPackages.size
    val totalCount = selectableApps.size
    val allSelected = totalCount > 0 && selectedCount == totalCount

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event != Lifecycle.Event.ON_RESUME) return@LifecycleEventObserver
            permissionManager.refresh()
            // Apps the stop run already handled are dropped without rescanning packages.
            vm.removeStoppedApps(ProcessManagerSession.consumeStoppedPackages())
            if (pendingAutomaticMode &&
                ProcessManagerAccessibility.isForceStopServiceEnabled(context)
            ) {
                automaticMode = true
                pendingAutomaticMode = false
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    fun startStopFlow() {
        val selectedApps = selectableApps.filter { it.packageName in selectedPackages }
        ProcessManagerSession.start(apps = selectedApps, automaticMode = automaticMode)
        showStopDialog = false
        navController.navigate(NavRoute.ProcessRunningAppsScreenRoute.route)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
    ) {
        AppBar(
            text = stringResource(R.string.process_manager),
            navItem = {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.bounceClick { navController.popBackStack() },
                )
            },
            menuItems = {
                Icon(
                    painter = painterResource(R.drawable.ic_info),
                    contentDescription = stringResource(R.string.info),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.bounceClick(),
                )
            },
        )

        when {
            !hasUsageAccess -> UsageAccessRequiredHint(
                modifier = Modifier.weight(1f),
                onAllowClick = {
                    permissionManager.openPermissionSettings(context, AppPermission.UsageAccess)
                },
            )

            uiState.isLoading -> ProcessManagerListShimmer(modifier = Modifier.weight(1f))
            uiState.isEmpty -> ProcessManagerEmptyHint(modifier = Modifier.weight(1f))
            else -> {
                ProcessManagerAutomaticModeBar(
                    checked = automaticMode,
                    onCheckedChange = { enabled ->
                        when {
                            !enabled -> {
                                automaticMode = false
                                pendingAutomaticMode = false
                            }

                            ProcessManagerAccessibility.isForceStopServiceEnabled(context) -> {
                                automaticMode = true
                            }
                            // Flag the intent so the switch flips itself once the user
                            // comes back from Accessibility settings with it granted.
                            else -> {
                                pendingAutomaticMode = true
                                context.showToast(accessibilityToast)
                                ProcessManagerAccessibility.openAccessibilitySettings(context)
                            }
                        }
                    },
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                )
                ProcessManagerSelectAllBar(
                    allSelected = allSelected,
                    selectedCount = selectedCount,
                    totalCount = totalCount,
                    onToggle = {
                        if (allSelected) {
                            selectedPackages.clear()
                        } else {
                            selectedPackages.addAll(selectableApps.map { it.packageName })
                        }
                    },
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
                ProcessManagerAppList(
                    modifier = Modifier.weight(1f),
                    installedApps = uiState.installedApps,
                    systemApps = uiState.systemApps,
                    vitalApps = uiState.vitalApps,
                    selectedPackages = selectedPackages,
                    onToggle = { pkg ->
                        if (pkg in selectedPackages) {
                            selectedPackages.remove(pkg)
                        } else {
                            selectedPackages.add(pkg)
                        }
                    },
                    onMenuClick = { propertiesApp = it },
                )
            }
        }

        if (hasUsageAccess) {
            AppButton(
                text = stringResource(R.string.stop),
                onClick = {
                    if (selectedCount == 0) {
                        context.showToast(selectAppsToast)
                        return@AppButton
                    }
                    showStopDialog = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 15.dp),
            )
        }
    }

    ProcessManagerProceedDialog(
        visible = showStopDialog,
        titleRes = if (automaticMode) R.string.automatic_mode else R.string.manual_stop,
        messageRes = if (automaticMode) {
            R.string.automatic_mode_message
        } else {
            R.string.manual_stop_message
        },
        onDismiss = { showStopDialog = false },
        onProceed = {
            // Accessibility can be revoked between switching it on and pressing Stop.
            if (automaticMode &&
                !ProcessManagerAccessibility.isForceStopServiceEnabled(context)
            ) {
                pendingAutomaticMode = true
                context.showToast(accessibilityToast)
                ProcessManagerAccessibility.openAccessibilitySettings(context)
                return@ProcessManagerProceedDialog
            }
            startStopFlow()
        },
    )

    ProcessManagerPropertiesSheet(
        app = propertiesApp,
        onDismiss = { propertiesApp = null },
        onAction = { action ->
            val app = propertiesApp ?: return@ProcessManagerPropertiesSheet
            when (action) {
                ProcessManagerPropertyAction.Settings ->
                    ProcessManagerAppActions.openSettings(context, app.packageName)

                ProcessManagerPropertyAction.Uninstall ->
                    ProcessManagerAppActions.uninstall(context, app.packageName)

                ProcessManagerPropertyAction.ShareApk ->
                    scope.launch { ProcessManagerAppActions.shareApk(context, app) }

                ProcessManagerPropertyAction.GooglePlay ->
                    ProcessManagerAppActions.openPlayStore(context, app.packageName)

                ProcessManagerPropertyAction.Open ->
                    ProcessManagerAppActions.launchApp(context, app.packageName)
            }
        },
    )
}
