package com.phone.cleaner.junk.remover.storage.boost.ui.screens.aicleaner

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import com.phone.cleaner.junk.remover.storage.boost.ui.common.MediaEmptyHint
import com.phone.cleaner.junk.remover.storage.boost.ui.common.MediaGrid
import com.phone.cleaner.junk.remover.storage.boost.ui.common.MediaGridShimmer
import com.phone.cleaner.junk.remover.storage.boost.ui.common.SelectAllAction
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateToSuccess
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.popBackStackOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.aicleaner.data.mediaItems
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.dialog.DeleteConfirmationDialog
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.AiCleanerViewModel
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import com.phone.cleaner.junk.remover.storage.boost.util.states.MediaLoadingState
import org.koin.androidx.compose.koinViewModel

@Composable
fun AiMediaSeeAllScreen(
    navController: NavHostController,
    mediaTypeArg: String,
    vm: AiCleanerViewModel = koinViewModel(),
) {
    val context = LocalContext.current
    val isVideo = remember(mediaTypeArg) { mediaTypeArg.equals("VIDEO", ignoreCase = true) }

    LaunchedEffect(isVideo) {
        if (isVideo) {
            if (vm.videosState.value is MediaLoadingState.Idle) vm.loadVideos(context)
        } else {
            if (vm.imagesState.value is MediaLoadingState.Idle) vm.loadImages(context)
        }
    }

    val state by if (isVideo) {
        vm.videosState.collectAsStateWithLifecycle()
    } else {
        vm.imagesState.collectAsStateWithLifecycle()
    }

    val allItems = state.mediaItems()
    val isLoading = state is MediaLoadingState.Loading || state is MediaLoadingState.Idle

    val selectedPaths = remember { SnapshotStateSet<String>() }

    LaunchedEffect(allItems) {
        val valid = allItems.map { it.path }.toHashSet()
        selectedPaths.retainAll(valid)
    }

    val selectedCount = selectedPaths.size
    val totalSelectedBytes = allItems.filter { it.path in selectedPaths }.sumOf { it.sizeInBytes }
    val allSelected = allItems.isNotEmpty() && allItems.all { it.path in selectedPaths }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val screenTitle = if (selectedCount > 0)
        stringResource(R.string.n_selected, selectedCount)
    else
        stringResource(if (isVideo) R.string.video else R.string.images)

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        AppBar(
            text = screenTitle,
            navItem = {
                if (selectedCount > 0) {
                    Icon(
                        painter = painterResource(R.drawable.ic_close),
                        contentDescription = stringResource(R.string.clear_selection),
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.bounceClick { selectedPaths.clear() },
                    )
                } else {
                    Icon(
                        painter = painterResource(R.drawable.ic_back),
                        contentDescription = stringResource(R.string.back),
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.bounceClick { navController.popBackStackOnClick() },
                    )
                }
            },
            menuItems = if (allItems.isNotEmpty()) {
                {
                    SelectAllAction(
                        allSelected = allSelected,
                        onToggle = {
                            if (allSelected) {
                                selectedPaths.removeAll(allItems.map { it.path }.toHashSet())
                            } else {
                                selectedPaths.addAll(allItems.map { it.path })
                            }
                        },
                    )
                }
            } else {
                null
            },
        )

        when {
            isLoading -> MediaGridShimmer(modifier = Modifier.weight(1f))
            allItems.isEmpty() -> MediaEmptyHint(modifier = Modifier.weight(1f))
            else -> MediaGrid(
                modifier = Modifier.weight(1f),
                items = allItems,
                isVideo = isVideo,
                selectedPaths = selectedPaths,
                onToggle = { path ->
                    if (path in selectedPaths) selectedPaths.remove(path)
                    else selectedPaths.add(path)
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
                cornerRadius = 12.dp,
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
                    callerRoute = NavRoute.AiCleanerScreenRoute.route,
                )
                }
            }
        },
    )
}
