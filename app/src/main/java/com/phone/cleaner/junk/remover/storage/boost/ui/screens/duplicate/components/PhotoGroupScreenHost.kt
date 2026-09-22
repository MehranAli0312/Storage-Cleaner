package com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.components

import androidx.compose.runtime.Composable
import com.phone.cleaner.junk.remover.storage.boost.ui.common.OnResumeEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateToSuccess
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.rememberCallerRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.PhotoGroupScreenContent
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.PhotoGroupViewModel

@Composable
internal fun PhotoGroupScreenHost(
    navController: NavHostController,
    viewModel: PhotoGroupViewModel,
    defaultTitleRes: Int,
    emptyMessageRes: Int,
    showKeepBestShots: Boolean = true,
) {
    val context = LocalContext.current
    val returnRoute = rememberCallerRoute(navController)

    OnResumeEffect {
        viewModel.loadGroups(context, force = false)
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedPaths by viewModel.selectedPaths.collectAsStateWithLifecycle()
    val keepBestShots by viewModel.keepBestShots.collectAsStateWithLifecycle()

    PhotoGroupScreenContent(
        navController = navController,
        uiState = uiState,
        selectedPaths = selectedPaths,
        keepBestShots = keepBestShots,
        defaultTitleRes = defaultTitleRes,
        emptyMessageRes = emptyMessageRes,
        showKeepBestShots = showKeepBestShots,
        onKeepBestShotsChange = viewModel::setKeepBestShots,
        onToggle = viewModel::toggleSelection,
        onSelectAll = viewModel::selectAll,
        onClearSelection = viewModel::clearSelection,
        onDelete = { onDone ->
            viewModel.deleteSelected { result ->
                if (result.deletedCount > 0) {
                    navController.navigateToSuccess(
                        deletedCount = result.deletedCount,
                        freedBytes = result.freedBytes,
                        callerRoute = returnRoute,
                    )
                }
                onDone()
            }
        },
    )
}
