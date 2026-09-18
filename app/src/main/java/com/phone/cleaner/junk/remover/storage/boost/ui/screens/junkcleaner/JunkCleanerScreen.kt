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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.phone.cleaner.junk.remover.storage.boost.ui.common.junk.CleanableListItem
import com.phone.cleaner.junk.remover.storage.boost.ui.common.junk.JunkCategoryHeaderRow
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.acceptNavigationClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.popBackStackOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.components.AppCachePermissionSheet
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.components.JunkStorageIndicator
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.models.AppCacheAccessStep
import com.phone.cleaner.junk.remover.storage.boost.accessibility.CleanerAccessibilitySettings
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

                items(
                    items = uiState.categories,
                    key = { "category_card_${it.type.name}" },
                    contentType = { "junk_category" },
                ) { category ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(13.dp),
                            verticalArrangement = Arrangement.spacedBy(20.dp),
                        ) {
                            val isLocked = category.type.requiresAutomationAccess && !uiState.hasAutomationAccess

                            JunkCategoryHeaderRow(
                                category = category,
                                onExpandClick = { viewModel.toggleCategoryExpand(category.type) },
                                onSelectAllClick = { viewModel.toggleCategorySelectAll(category.type) },
                                isLocked = isLocked,
                                onLockedClick = {
                                    val nextStep = AppCacheAccessStep.next(context)
                                    if (nextStep == null) {
                                        viewModel.syncAutomationAccess()
                                    } else {
                                        appCacheAccessStep = nextStep
                                    }
                                },
                            )

                            if (!isLocked && category.type.isExpandable && category.isExpanded && category.items.isNotEmpty()) {
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(max = 360.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    userScrollEnabled = category.items.size > 5,
                                ) {
                                    items(
                                        items = category.items,
                                        key = { it.id },
                                    ) { item ->
                                        CleanableListItem(
                                            item = item,
                                            isSelected = item.id in category.selectedIds,
                                            onSelectionChange = { isSelected ->
                                                viewModel.toggleItemSelection(
                                                    type = category.type,
                                                    itemId = item.id,
                                                    isSelected = isSelected,
                                                )
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                            showSize = category.type.showsSize,
                                        )
                                    }
                                }
                            }
                        }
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

    AppCachePermissionSheet(
        step = appCacheAccessStep,
        onDismiss = { appCacheAccessStep = null },
        onOpenSettings = { step ->
            if (navController.acceptNavigationClick()) {
                appCacheAccessStep = null
                when (step) {
                    AppCacheAccessStep.UsageAccess -> permissionManager.openPermissionSettings(
                        context,
                        AppPermission.UsageAccess,
                    )

                    AppCacheAccessStep.Accessibility ->
                        CleanerAccessibilitySettings.open(context)
                }
            }
        },
    )
}

