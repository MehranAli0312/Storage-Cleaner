package com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermission
import com.phone.cleaner.junk.remover.storage.boost.permission.LocalAppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AnimatedButton
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.common.junk.AppCacheAccessSheet
import com.phone.cleaner.junk.remover.storage.boost.ui.common.junk.AppCacheAccessStep
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.acceptNavigationClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.popBackStackOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.components.JunkCategoryCard
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.components.JunkSectionHeader
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.components.JunkStorageIndicator
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.dialog.DeleteConfirmationDialog
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.JunkCleanerViewModel
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import org.koin.androidx.compose.koinViewModel

@Composable
fun JunkCleanerScreen(
    navController: NavHostController,
    viewModel: JunkCleanerViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val permissionManager = LocalAppPermissionManager.current
    var appCacheAccessStep by remember { mutableStateOf<AppCacheAccessStep?>(null) }
    var showBrowserDataWarning by remember { mutableStateOf(false) }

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

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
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

        Column(
            modifier = Modifier
                .weight(1f)
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(15.dp),
            ) {
                if (uiState.hasSelectedItems) {
                    item(key = "junk_storage_indicator") {
                        JunkStorageIndicator(
                            modifier = Modifier.fillMaxWidth(),
                            selectedCount = uiState.totalSelectedCount,
                            totalSizeBytes = uiState.totalSelectedSizeBytes,
                        )
                    }
                }

                uiState.sections.forEach { section ->
                    item(
                        key = "section_header_${section.group.name}",
                        contentType = "junk_section_header",
                    ) {
                        JunkSectionHeader(group = section.group)
                    }

                    items(
                        items = section.categories,
                        key = { "category_card_${it.type.name}" },
                        contentType = { "junk_category" },
                    ) { category ->
                        JunkCategoryCard(
                            category = category,
                            isLocked = if (category.type.requiresAutomationAccess) {
                                !uiState.hasAutomationAccess
                            } else {
                                !uiState.hasStorageAccess
                            },
                            onExpandClick = { viewModel.toggleCategoryExpand(category.type) },
                            onSelectAllClick = { viewModel.toggleCategorySelectAll(category.type) },
                            onLockedClick = {
                                if (!category.type.requiresAutomationAccess) {
                                    permissionManager.openPermissionSettings(
                                        context,
                                        AppPermission.AllFilesAccess,
                                    )
                                    return@JunkCategoryCard
                                }
                                val nextStep = AppCacheAccessStep.next(context)
                                if (nextStep == null) {
                                    viewModel.syncAutomationAccess()
                                } else {
                                    appCacheAccessStep = nextStep
                                }
                            },
                            onItemSelectionChange = { itemId, isSelected ->
                                viewModel.toggleItemSelection(
                                    type = category.type,
                                    itemId = itemId,
                                    isSelected = isSelected,
                                )
                            },
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = uiState.hasSelectedItems,
                enter = slideInVertically(initialOffsetY = { it }),
                exit = slideOutVertically(targetOffsetY = { it }),
            ) {
                Column {
                    AnimatedButton(
                        enabled = !uiState.isCleaning,
                        onClick = {
                            if (uiState.hasSelectedBrowserData) {
                                showBrowserDataWarning = true
                            } else {
                                navController.navigateOnClick(NavRoute.CleanerProcessingScreenRoute.route)
                            }
                        },
                    ) {
                        Text(
                            text = if (uiState.totalSelectedSizeBytes > 0L) {
                                stringResource(
                                    R.string.clean_button,
                                    uiState.totalSelectedSizeBytes.formatStorageSize(),
                                )
                            } else {
                                stringResource(R.string.clean)
                            },
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                            ),
                        )
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }

    DeleteConfirmationDialog(
        visible = showBrowserDataWarning,
        onDismiss = { showBrowserDataWarning = false },
        onConfirm = {
            showBrowserDataWarning = false
            navController.navigateOnClick(NavRoute.CleanerProcessingScreenRoute.route)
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

