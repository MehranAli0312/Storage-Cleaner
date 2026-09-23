package com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateSet
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateToSuccess
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.popBackStackOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.dialog.DeleteConfirmationDialog
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.components.WaSeeAllLayout
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.data.allItems
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.data.isLoading
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.WhatsAppMediaVM
import com.phone.cleaner.junk.remover.storage.boost.util.WhatsAppMediaType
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
        runCatching { WhatsAppMediaType.valueOf(mediaTypeArg) }
            .getOrDefault(WhatsAppMediaType.IMAGE)
            .takeIf { it == WhatsAppMediaType.VIDEO } ?: WhatsAppMediaType.IMAGE
    }

    LaunchedEffect(mediaType) {
        when (mediaType) {
            WhatsAppMediaType.VIDEO ->
                if (vm.videosState.value is WhatsAppMediaLoadingState.Idle) vm.loadVideos(context)

            else ->
                if (vm.imagesState.value is WhatsAppMediaLoadingState.Idle) vm.loadImages(context)
        }
    }

    val state by if (mediaType == WhatsAppMediaType.VIDEO) {
        vm.videosState.collectAsStateWithLifecycle()
    } else {
        vm.imagesState.collectAsStateWithLifecycle()
    }

    val selectedPaths = remember { SnapshotStateSet<String>() }
    var showDeleteDialog by remember { mutableStateOf(false) }

    WaSeeAllLayout(
        type = mediaType,
        items = state.allItems(),
        isLoading = state.isLoading(),
        showDirectionTabs = true,
        selectedPaths = selectedPaths,
        onBack = { navController.popBackStackOnClick() },
        onOpen = { entity ->
            val route = if (mediaType == WhatsAppMediaType.VIDEO) {
                NavRoute.VideoPlayerScreenRoute.createRoute(entity.path)
            } else {
                NavRoute.ImageViewerScreenRoute.createRoute(entity.path)
            }
            navController.navigateOnClick(route)
        },
        onDelete = { showDeleteDialog = true },
    )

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
