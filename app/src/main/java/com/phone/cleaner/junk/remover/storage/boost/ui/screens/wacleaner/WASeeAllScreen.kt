package com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateSet
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AnimatedButton
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.SelectAllAction
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateToSuccess
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.popBackStackOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.dialog.DeleteConfirmationDialog
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.components.WaEmptySeeAllHint
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.components.WaGridShimmer
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.components.WaMediaGrid
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.data.tabItems
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.WhatsAppMediaVM
import com.phone.cleaner.junk.remover.storage.boost.util.WhatsAppMediaType
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import com.phone.cleaner.junk.remover.storage.boost.util.states.WhatsAppMediaLoadingState
import org.koin.androidx.compose.koinViewModel

@Composable
fun WASeeAllScreen(
    navController: NavHostController,
    mediaTypeArg: String,
    vm: WhatsAppMediaVM = koinViewModel(),
) {
    val context = LocalContext.current
    val mediaType = remember(mediaTypeArg) {
        runCatching { WhatsAppMediaType.valueOf(mediaTypeArg) }.getOrDefault(WhatsAppMediaType.IMAGE)
    }

    LaunchedEffect(mediaType) {
        when (mediaType) {
            WhatsAppMediaType.IMAGE ->
                if (vm.imagesState.value is WhatsAppMediaLoadingState.Idle) vm.loadImages(context)

            WhatsAppMediaType.VIDEO ->
                if (vm.videosState.value is WhatsAppMediaLoadingState.Idle) vm.loadVideos(context)

            else -> {}
        }
    }

    val state by when (mediaType) {
        WhatsAppMediaType.IMAGE -> vm.imagesState.collectAsStateWithLifecycle()
        WhatsAppMediaType.VIDEO -> vm.videosState.collectAsStateWithLifecycle()
        else -> vm.imagesState.collectAsStateWithLifecycle()
    }

    val receivedItems = state.tabItems(isSent = false)
    val sentItems = state.tabItems(isSent = true)
    val isLoading =
        state is WhatsAppMediaLoadingState.Loading || state is WhatsAppMediaLoadingState.Idle

    var selectedTab by remember { mutableIntStateOf(0) }
    val currentItems = if (selectedTab == 0) receivedItems else sentItems

    val selectedPaths = remember { SnapshotStateSet<String>() }

    LaunchedEffect(currentItems) {
        val validPaths = currentItems.map { it.path }.toHashSet()
        selectedPaths.retainAll(validPaths)
    }

    val selectedCount = selectedPaths.size
    val totalSelectedBytes = currentItems
        .filter { it.path in selectedPaths }
        .sumOf { it.sizeInBytes }
    val allSelected = currentItems.isNotEmpty() && currentItems.all { it.path in selectedPaths }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val screenTitle = if (selectedCount > 0)
        stringResource(R.string.n_selected, selectedCount)
    else
        stringResource(if (mediaType == WhatsAppMediaType.IMAGE) R.string.images else R.string.video)

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        AppBar(
            text = screenTitle,
            navItem = {
                if (selectedCount > 0) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_close),
                        contentDescription = stringResource(R.string.clear_selection),
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.bounceClick {
                            selectedPaths.clear()
                        }
                    )
                } else {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_back),
                        contentDescription = stringResource(R.string.back),
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.bounceClick {
                            navController.popBackStackOnClick()
                        }
                    )
                }
            },
            menuItems = if (currentItems.isNotEmpty()) {
                {
                    SelectAllAction(
                        allSelected = allSelected,
                        onToggle = {
                            if (allSelected) {
                                selectedPaths.removeAll(currentItems.map { it.path }.toHashSet())
                            } else {
                                selectedPaths.addAll(currentItems.map { it.path })
                            }
                        },
                    )
                }
            } else {
                null
            },
        )

        SecondaryTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.background,
            divider = {
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                    thickness = 0.5.dp,
                )
            },
            indicator = {
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(selectedTab, matchContentSize = true),
                )
            },
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0; selectedPaths.clear() },
                selectedContentColor = MaterialTheme.colorScheme.primary,
                unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.9f),
                text = {
                    Text(
                        text = stringResource(R.string.received),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (selectedTab == 0) FontWeight.SemiBold else FontWeight.Normal,
                        ),
                    )
                },
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1; selectedPaths.clear() },
                selectedContentColor = MaterialTheme.colorScheme.primary,
                unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.9f),
                text = {
                    Text(
                        text = stringResource(R.string.sent),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (selectedTab == 1) FontWeight.SemiBold else FontWeight.Normal,
                        ),
                    )
                },
            )
        }

        when {
            isLoading -> WaGridShimmer(modifier = Modifier.weight(1f))
            currentItems.isEmpty() -> WaEmptySeeAllHint(modifier = Modifier.weight(1f))
            else -> WaMediaGrid(
                modifier = Modifier.weight(1f),
                items = currentItems,
                selectedPaths = selectedPaths,
                mediaType = mediaType,
                onToggle = { path ->
                    if (path in selectedPaths) selectedPaths.remove(path) else selectedPaths.add(
                        path
                    )
                },
                onPlay = { path ->
                    navController.navigateOnClick(NavRoute.VideoPlayerScreenRoute.createRoute(path))
                },
                onPreview = { path ->
                    navController.navigateOnClick(NavRoute.ImageViewerScreenRoute.createRoute(path))
                },
            )
        }

        AnimatedVisibility(
            visible = selectedCount > 0,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
        ) {
            AnimatedButton(
                onClick = { showDeleteDialog = true },
            ) {
                Text(
                    text = stringResource(
                        R.string.delete_button,
                        totalSelectedBytes.formatStorageSize()
                    ),
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                    ),
                )
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
    }

    DeleteConfirmationDialog(
        visible = showDeleteDialog,
        onDismiss = { showDeleteDialog = false },
        onConfirm = {
            showDeleteDialog = false
            vm.deleteFiles(selectedPaths.toList()) { result ->
                selectedPaths.clear()
                if (result.deletedCount > 0) {
                    navController.navigateToSuccess(
                        deletedCount = result.deletedCount,
                        freedBytes = result.freedBytes,
                        callerRoute = NavRoute.WACleanerScreenRoute.route,
                    )
                }
            }
        },
    )
}
