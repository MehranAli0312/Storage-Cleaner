package com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermission
import com.phone.cleaner.junk.remover.storage.boost.permission.LocalAppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AnimatedButton
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppManagerSortDropdownRow
import com.phone.cleaner.junk.remover.storage.boost.ui.common.MediaEmptyHint
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.acceptNavigationClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateToSuccess
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.popBackStackOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.components.ApkEmptyHint
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.components.ApkList
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.components.ApkListShimmer
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.components.UsageAccessRequiredHint
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.data.appItems
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.AppsUiState
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.AppsViewModel
import com.phone.cleaner.junk.remover.storage.boost.util.AppManagerSortOption
import com.phone.cleaner.junk.remover.storage.boost.util.sortedByAppManagerOption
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
    val apps = remember(uiState) { uiState.appItems() }
    var sortOption by remember { mutableStateOf(AppManagerSortOption.SIZE) }
    val listState = rememberLazyListState()
    val sortedApps = remember(apps, sortOption) {
        apps.sortedByAppManagerOption(
            option = sortOption,
            sizeSelector = { it.sizeKb.toLong() * 1024L },
            usageSelector = { it.lastUsedTimeMs },
        )
    }

    LaunchedEffect(sortOption) {
        listState.scrollToItem(0)
    }

    var selectedPath by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(sortedApps) {
        if (selectedPath != null && sortedApps.none { it.path == selectedPath }) {
            selectedPath = null
        }
    }

    var pendingUninstallApp by remember { mutableStateOf<AppInfo?>(null) }

    val uninstallLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        val uninstallingApp = pendingUninstallApp
        pendingUninstallApp = null
        selectedPath = null
        if (uninstallingApp == null) {
            vm.loadUserInstalledApps(force = true)
        } else {
            vm.onUninstallFinished(uninstallingApp) {
                navController.navigateToSuccess(
                    deletedCount = 1,
                    freedBytes = uninstallingApp.sizeKb.toLong() * 1024L,
                    callerRoute = NavRoute.AppCleanerScreenRoute.route,
                )
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        AppBar(
            text = stringResource(R.string.app_cleaner),
            navItem = {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.bounceClick { navController.popBackStackOnClick() },
                )
            },
            menuItems = { },
        )

        when (val state = uiState) {
            is AppsUiState.UsageAccessRequired -> UsageAccessRequiredHint(
                modifier = Modifier.weight(1f),
                onAllowClick = {
                    if (navController.acceptNavigationClick()) {
                        permissionManager.openPermissionSettings(context)
                    }
                },
            )

            is AppsUiState.Loading -> ApkListShimmer(modifier = Modifier.weight(1f))

            is AppsUiState.Error -> MediaEmptyHint(
                modifier = Modifier.weight(1f),
                message = state.message,
            )

            is AppsUiState.Content -> if (sortedApps.isEmpty()) {
                ApkEmptyHint(modifier = Modifier.weight(1f))
            } else {
                AppManagerSortDropdownRow(
                    selected = sortOption,
                    onSelected = { sortOption = it },
                )
                ApkList(
                    modifier = Modifier.weight(1f),
                    listState = listState,
                    items = sortedApps,
                    selectedPath = selectedPath,
                    onSelect = { path -> selectedPath = if (selectedPath == path) null else path },
                )
            }
        }

        AnimatedVisibility(
            visible = selectedPath != null,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
        ) {
            AnimatedButton(
                onClick = {
                    if (navController.acceptNavigationClick()) {
                        val app = sortedApps.find { it.path == selectedPath }
                        if (app != null && app.packageName.isNotEmpty()) {
                            pendingUninstallApp = app
                            uninstallLauncher.launch(
                                Intent(
                                    Intent.ACTION_DELETE,
                                    Uri.fromParts("package", app.packageName, null),
                                )
                            )
                        }
                    }
                },
            ) {
                Text(
                    text = stringResource(R.string.uninstall_button),
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                    ),
                )
            }
        }

        Spacer(Modifier.height(20.dp))
    }
}
