package com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermission
import com.phone.cleaner.junk.remover.storage.boost.permission.LocalAppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.SelectionActionBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.common.freesSizeLabel
import com.phone.cleaner.junk.remover.storage.boost.ui.common.isProUser
import com.phone.cleaner.junk.remover.storage.boost.ui.common.junk.AppCacheAccessSheet
import com.phone.cleaner.junk.remover.storage.boost.ui.common.junk.AppCacheAccessStep
import com.phone.cleaner.junk.remover.storage.boost.ui.common.selectedItemsTitle
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.acceptNavigationClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateToCleanerProcessing
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.popBackStackOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.dialog.DeleteConfirmationDialog
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.components.JunkCleanerContent
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.components.JunkItemPeekDialog
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.components.JunkScanAgainButton
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.JunkCleanerViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun JunkCleanerScreen(
    navController: NavHostController,
    viewModel: JunkCleanerViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isPro = isProUser()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val permissionManager = LocalAppPermissionManager.current
    var appCacheAccessStep by remember { mutableStateOf<AppCacheAccessStep?>(null) }
    var showBrowserDataWarning by remember { mutableStateOf(false) }
    var peekTypeName by rememberSaveable { mutableStateOf<String?>(null) }
    var peekItemId by rememberSaveable { mutableStateOf<String?>(null) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                permissionManager.refresh()
                viewModel.syncStorageAccess()
                viewModel.syncAutomationAccess()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    fun requestAutomationAccess() {
        val nextStep = AppCacheAccessStep.next(context)
        if (nextStep == null) viewModel.syncAutomationAccess() else appCacheAccessStep = nextStep
    }

    fun startCleaning() {
        if (navController.acceptNavigationClick() && viewModel.startCleaning()) {
            navController.navigateToCleanerProcessing(NavRoute.HomeScreenRoute.route)
        }
    }

    val isClean = !uiState.isScanning && uiState.categories.all { it.items.isEmpty() }

    Column(modifier = Modifier.fillMaxSize()) {
        AppBar(
            text = stringResource(R.string.cleaner),
            navItem = {
                Icon(
                    painter = painterResource(id = R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.bounceClick { navController.popBackStackOnClick() },
                )
            },
            menuItems = {},
        )

        JunkCleanerContent(
            uiState = uiState,
            isPro = isPro,
            modifier = Modifier.weight(1f),
            onExpandClick = viewModel::toggleCategoryExpand,
            onSelectAllClick = viewModel::toggleCategorySelectAll,
            onGroupToggle = { group -> viewModel.toggleGroupSelection(group, isPro) },
            onLockedClick = { type ->
                if (type.requiresAutomationAccess) {
                    requestAutomationAccess()
                } else {
                    permissionManager.openPermissionSettings(context, AppPermission.AllFilesAccess)
                }
            },
            onProLockedClick = { navController.navigateOnClick(NavRoute.ProScreenRoute.route) },
            onItemClick = { category, item ->
                viewModel.toggleItemSelection(category.type, item.id, item.id !in category.selectedIds)
            },
            onItemLongClick = { category, item ->
                peekTypeName = category.type.name
                peekItemId = item.id
            },
            onEnableAutoClean = ::requestAutomationAccess,
        )

        if (isClean) {
            JunkScanAgainButton(onClick = viewModel::scanAll)
        }

        SelectionActionBar(
            visible = uiState.hasSelectedItems && !uiState.isScanning,
            title = selectedItemsTitle(uiState.totalSelectedCount),
            subtitle = uiState.totalSelectedSizeBytes.takeIf { it > 0L }?.let { freesSizeLabel(it) },
            actionLabel = stringResource(R.string.clean),
            actionIcon = R.drawable.ic_hero_sparkle,
            actionColor = MaterialTheme.colorScheme.primary,
            enabled = !uiState.isCleaning,
            onAction = {
                if (uiState.hasSelectedBrowserData) {
                    showBrowserDataWarning = true
                } else {
                    startCleaning()
                }
            },
        )
    }

    val peekCategory = peekTypeName?.let { name -> uiState.categories.firstOrNull { it.type.name == name } }
    val peekItem = peekCategory?.items?.firstOrNull { it.id == peekItemId }
    if (peekCategory != null && peekItem != null) {
        JunkItemPeekDialog(
            item = peekItem,
            type = peekCategory.type,
            isSelected = peekItem.id in peekCategory.selectedIds,
            onDismiss = { peekItemId = null },
            onToggle = {
                viewModel.toggleItemSelection(peekCategory.type, peekItem.id, peekItem.id !in peekCategory.selectedIds)
                peekItemId = null
            },
        )
    }

    DeleteConfirmationDialog(
        visible = showBrowserDataWarning,
        onDismiss = { showBrowserDataWarning = false },
        onConfirm = {
            showBrowserDataWarning = false
            startCleaning()
        },
        title = stringResource(R.string.browser_data_warning_title),
        message = stringResource(R.string.browser_data_warning_message),
    )

    AppCacheAccessSheet(
        step = appCacheAccessStep,
        onDismiss = { appCacheAccessStep = null },
        canOpenSettings = { navController.acceptNavigationClick() },
    )
}
