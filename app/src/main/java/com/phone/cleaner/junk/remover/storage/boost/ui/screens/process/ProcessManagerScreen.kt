package com.phone.cleaner.junk.remover.storage.boost.ui.screens.process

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
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermission
import com.phone.cleaner.junk.remover.storage.boost.permission.LocalAppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppButton
import com.phone.cleaner.junk.remover.storage.boost.ui.common.SelectAllAction
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.components.UsageAccessRequiredHint
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.components.ProcessManagerAccessibilitySheet
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.components.ProcessManagerAppList
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.components.ProcessManagerEmptyHint
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.components.ProcessManagerListShimmer
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.components.ProcessManagerPropertiesSheet
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.data.ProcessManagerAccessibility
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.data.ProcessManagerAppActions
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.data.ProcessManagerPropertyAction
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.data.ProcessManagerSession
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.ProcessManagerViewModel
import com.example.common.showToast
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

/**
 * [preselectPackage] is the app Battery Drain sent the user here to deal with. It is ticked
 * once, after the running list lands, and only if it is actually running: an app the system
 * is not running has nothing to stop, and inventing a row for it would say otherwise.
 */
@Composable
fun ProcessManagerScreen(
    navController: NavHostController,
    preselectPackage: String? = null,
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
    var pendingStopRequest by remember { mutableStateOf(false) }
    var showAccessibilitySheet by remember { mutableStateOf(false) }
    var propertiesApp by remember { mutableStateOf<AppInfo?>(null) }

    val runningApps = uiState.apps

    // Toast text is resolved here so the callback below stays outside the composition.
    val selectAppsToast = stringResource(R.string.select_apps_to_stop)

    LaunchedEffect(Unit) { permissionManager.refresh() }

    LaunchedEffect(hasUsageAccess) {
        if (hasUsageAccess) {
            vm.loadApps()
        } else {
            permissionManager.requestAttention(AppPermission.UsageAccess)
        }
    }

    LaunchedEffect(runningApps, uiState.isLoading) {
        val valid = runningApps.map { it.packageName }.toHashSet()
        selectedPackages.retainAll(valid)
    }

    // Applied once so the tick survives the user clearing it, and skipped silently when the
    // app is not in the running list — the screen still opens, just with nothing selected.
    var preselectApplied by remember(preselectPackage) { mutableStateOf(preselectPackage == null) }
    LaunchedEffect(runningApps, uiState.isLoading, preselectApplied) {
        val target = preselectPackage
        if (preselectApplied || target == null || uiState.isLoading) return@LaunchedEffect
        if (runningApps.any { it.packageName == target }) {
            selectedPackages.add(target)
        }
        preselectApplied = true
    }

    val skipStartIntro by vm.skipStartIntro.collectAsStateWithLifecycle()
    val selectedCount = selectedPackages.size
    val allSelected = runningApps.isNotEmpty() && selectedCount == runningApps.size

    // The run itself lives in the session, so this screen owns the hand-off to the result screen
    // no matter whether the intro was shown or skipped.
    val stopState by ProcessManagerSession.state.collectAsStateWithLifecycle()
    LaunchedEffect(stopState.isFinished) {
        if (stopState.isFinished) {
            navController.navigate(NavRoute.ProcessManagerSuccessScreenRoute.route)
        }
    }

    fun beginStopRun() {
        val selectedApps = runningApps.filter { it.packageName in selectedPackages }
        if (selectedApps.isEmpty()) return
        ProcessManagerSession.prepare(selectedApps)
        if (skipStartIntro) {
            // The user asked not to see the intro again: go straight into App Info.
            ProcessManagerAppActions.startForceStopRun(context)
        } else {
            navController.navigate(NavRoute.ProcessManagerStartScreenRoute.route)
        }
    }

    DisposableEffect(lifecycleOwner, skipStartIntro) {
        val observer = LifecycleEventObserver { _, event ->
            if (event != Lifecycle.Event.ON_RESUME) return@LifecycleEventObserver
            permissionManager.refresh()
            // Apps the stop run already handled are dropped without rescanning packages.
            vm.removeStoppedApps(ProcessManagerSession.consumeStoppedPackages())
            // The user was sent to accessibility settings from Stop; pick that flow back up.
            if (pendingStopRequest &&
                ProcessManagerAccessibility.isForceStopServiceEnabled(context)
            ) {
                pendingStopRequest = false
                showAccessibilitySheet = false
                beginStopRun()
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
            text = stringResource(R.string.process_manager),
            navItem = {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.bounceClick { navController.popBackStack() },
                )
            },
            menuItems = if (hasUsageAccess && runningApps.isNotEmpty()) {
                {
                    SelectAllAction(
                        allSelected = allSelected,
                        onToggle = {
                            if (allSelected) {
                                selectedPackages.clear()
                            } else {
                                selectedPackages.addAll(runningApps.map { it.packageName })
                            }
                        },
                    )
                }
            } else {
                null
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
                ProcessManagerAppList(
                    modifier = Modifier.weight(1f),
                    apps = runningApps,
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
                    // Stopping always runs automatically, so accessibility is required upfront.
                    if (!ProcessManagerAccessibility.isForceStopServiceEnabled(context)) {
                        showAccessibilitySheet = true
                        return@AppButton
                    }
                    beginStopRun()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 15.dp),
            )
        }
    }

    ProcessManagerAccessibilitySheet(
        visible = showAccessibilitySheet,
        onDismiss = { showAccessibilitySheet = false },
        onOpenSettings = {
            // Kept open behind Settings so a denied permission still explains itself on return.
            pendingStopRequest = true
            ProcessManagerAccessibility.openAccessibilitySettings(context)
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
