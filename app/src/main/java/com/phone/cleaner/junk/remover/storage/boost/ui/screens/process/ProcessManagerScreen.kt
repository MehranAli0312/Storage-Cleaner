package com.phone.cleaner.junk.remover.storage.boost.ui.screens.process

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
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
import com.phone.cleaner.junk.remover.storage.boost.ui.common.SelectAllAction
import com.phone.cleaner.junk.remover.storage.boost.ui.common.SelectionActionBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.applist.AppListEmptyHint
import com.phone.cleaner.junk.remover.storage.boost.ui.common.applist.AppListShimmer
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.acceptNavigationClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateClearingBackStack
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.popBackStackOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.components.ProcessManagerAccessibilitySheet
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.components.ProcessManagerAppList
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.components.ProcessManagerQuickActionsDialog
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.data.ProcessManagerAccessibility
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.data.ProcessManagerAppActions
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.data.ProcessManagerSession
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.ProcessManagerViewModel
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import java.text.NumberFormat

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
    var peekPackage by remember { mutableStateOf<String?>(null) }

    val runningApps = uiState.apps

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

    var preselectApplied by remember(preselectPackage) { mutableStateOf(preselectPackage == null) }
    LaunchedEffect(runningApps, uiState.isComplete, preselectApplied) {
        val target = preselectPackage
        if (preselectApplied || target == null) return@LaunchedEffect
        if (runningApps.any { it.packageName == target }) {
            selectedPackages.add(target)
            preselectApplied = true
        } else if (uiState.isComplete) {
            preselectApplied = true
        }
    }

    val skipStartIntro by vm.skipStartIntro.collectAsStateWithLifecycle()
    val selectedApps = runningApps.filter { it.packageName in selectedPackages }
    val isSelectionMode = selectedApps.isNotEmpty()
    val allSelected = runningApps.isNotEmpty() && selectedApps.size == runningApps.size

    val stopState by ProcessManagerSession.state.collectAsStateWithLifecycle()
    LaunchedEffect(stopState.isFinished) {
        if (stopState.isFinished) {
            navController.navigateClearingBackStack(
                NavRoute.ProcessManagerSuccessScreenRoute.route,
            )
        }
    }

    fun beginStopRun() {
        val appsToStop = runningApps.filter { it.packageName in selectedPackages }
        if (appsToStop.isEmpty()) return
        ProcessManagerSession.prepare(appsToStop)
        if (skipStartIntro) {
            ProcessManagerAppActions.startForceStopRun(context)
        } else {
            navController.navigate(NavRoute.ProcessManagerStartScreenRoute.route)
        }
    }

    fun toggleSelection(packageName: String) {
        if (!selectedPackages.remove(packageName)) selectedPackages.add(packageName)
    }

    DisposableEffect(lifecycleOwner, skipStartIntro) {
        val observer = LifecycleEventObserver { _, event ->
            if (event != Lifecycle.Event.ON_RESUME) return@LifecycleEventObserver
            permissionManager.refresh()
            vm.removeStoppedApps(ProcessManagerSession.consumeStoppedPackages())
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

    BackHandler(enabled = isSelectionMode) {
        selectedPackages.clear()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
    ) {
        AppBar(
            text = if (isSelectionMode) {
                stringResource(R.string.n_selected, selectedApps.size)
            } else {
                stringResource(R.string.process_manager)
            },
            navItem = {
                Icon(
                    painter = painterResource(if (isSelectionMode) R.drawable.ic_close else R.drawable.ic_back),
                    contentDescription = stringResource(if (isSelectionMode) R.string.clear_selection else R.string.back),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.bounceClick {
                        if (isSelectionMode) selectedPackages.clear() else navController.popBackStackOnClick()
                    },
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

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            when {
                !hasUsageAccess -> PermissionNoticeCard(
                    permission = AppPermission.UsageAccess,
                    pulseTrigger = permissionUiState.pulseTrigger,
                    onGoClick = {
                        if (navController.acceptNavigationClick()) {
                            permissionManager.openPermissionSettings(context, AppPermission.UsageAccess)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )

                uiState.isLoading -> AppListShimmer(modifier = Modifier.fillMaxSize())

                uiState.isEmpty -> AppListEmptyHint(
                    message = stringResource(R.string.no_apps_found),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )

                else -> ProcessManagerAppList(
                    modifier = Modifier.fillMaxSize(),
                    apps = runningApps,
                    selectedPackages = selectedPackages,
                    onToggle = ::toggleSelection,
                    onPeek = { peekPackage = it.packageName },
                )
            }

            SelectionActionBar(
                visible = hasUsageAccess && isSelectionMode,
                title = pluralStringResource(
                    R.plurals.am_apps_selected,
                    selectedApps.size,
                    NumberFormat.getIntegerInstance().format(selectedApps.size),
                ),
                actionLabel = stringResource(R.string.stop),
                actionIcon = R.drawable.ic_app_action_stop,
                actionColor = MaterialTheme.colorScheme.primary,
                onAction = {
                    if (!ProcessManagerAccessibility.isForceStopServiceEnabled(context)) {
                        showAccessibilitySheet = true
                    } else if (navController.acceptNavigationClick()) {
                        beginStopRun()
                    }
                },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }

    ProcessManagerAccessibilitySheet(
        visible = showAccessibilitySheet,
        onDismiss = { showAccessibilitySheet = false },
        onOpenSettings = {
            if (navController.acceptNavigationClick()) {
                pendingStopRequest = true
                ProcessManagerAccessibility.openAccessibilitySettings(context)
            }
        },
    )

    val peekApp = peekPackage?.let { packageName -> runningApps.find { it.packageName == packageName } }
    if (peekApp != null) {
        fun runAppAction(action: () -> Unit) {
            if (navController.acceptNavigationClick()) action()
        }
        ProcessManagerQuickActionsDialog(
            app = peekApp,
            isSelected = peekApp.packageName in selectedPackages,
            onDismiss = { peekPackage = null },
            onToggleSelect = { toggleSelection(peekApp.packageName) },
            onOpen = { runAppAction { ProcessManagerAppActions.launchApp(context, peekApp.packageName) } },
            onAppInfo = { runAppAction { ProcessManagerAppActions.openSettings(context, peekApp.packageName) } },
            onGooglePlay = { runAppAction { ProcessManagerAppActions.openPlayStore(context, peekApp.packageName) } },
            onShareApk = { runAppAction { scope.launch { ProcessManagerAppActions.shareApk(context, peekApp) } } },
            onUninstall = { runAppAction { ProcessManagerAppActions.uninstall(context, peekApp.packageName) } },
        )
    }
}
