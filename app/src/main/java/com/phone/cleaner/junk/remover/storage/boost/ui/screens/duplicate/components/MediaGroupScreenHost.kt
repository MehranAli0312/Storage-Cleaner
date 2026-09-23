package com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.components

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.ui.common.OnResumeEffect
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateToSuccess
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.popBackStackOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.rememberCallerRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.MediaGroupScreenContent
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models.MediaGroupKind
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.PhotoGroupViewModel

@Composable
internal fun MediaGroupScreenHost(
    navController: NavHostController,
    viewModel: PhotoGroupViewModel,
    kind: MediaGroupKind,
    @StringRes defaultTitleRes: Int,
    @StringRes emptyMessageRes: Int,
) {
    val context = LocalContext.current
    val returnRoute = rememberCallerRoute(navController)

    OnResumeEffect {
        viewModel.loadGroups(context, force = false)
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedPaths by viewModel.selectedPaths.collectAsStateWithLifecycle()
    val keepBestShots by viewModel.keepBestShots.collectAsStateWithLifecycle()

    MediaGroupScreenContent(
        uiState = uiState,
        kind = kind,
        selectedPaths = selectedPaths,
        keepBestShots = keepBestShots,
        defaultTitleRes = defaultTitleRes,
        emptyMessageRes = emptyMessageRes,
        onBack = { navController.popBackStackOnClick() },
        onOpen = { file ->
            val route = when (kind) {
                MediaGroupKind.PHOTO -> NavRoute.ImageViewerScreenRoute.createRoute(file.path)
                MediaGroupKind.VIDEO -> NavRoute.VideoPlayerScreenRoute.createRoute(file.path)
            }
            navController.navigateOnClick(route)
        },
        onKeepBestShotsChange = viewModel::setKeepBestShots,
        onToggle = viewModel::toggleSelection,
        onSetSelection = viewModel::setSelection,
        onSelectAll = viewModel::selectAll,
        onClearSelection = viewModel::clearSelection,
        onDelete = {
            viewModel.deleteSelected { result ->
                if (result.deletedCount > 0) {
                    navController.navigateToSuccess(
                        deletedCount = result.deletedCount,
                        freedBytes = result.freedBytes,
                        callerRoute = returnRoute,
                    )
                }
            }
        },
    )
}
