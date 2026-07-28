package com.example.alldoccompose.ui.screens.duplicate

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.alldoccompose.R
import com.example.alldoccompose.ui.graph.NavRoute
import com.example.alldoccompose.ui.graph.navigateToDeletionSuccess
import com.example.alldoccompose.ui.vm.DuplicatePhotoViewModel
import com.example.alldoccompose.ui.vm.PhotoGroupViewModel
import com.example.alldoccompose.ui.vm.ScreenshotPhotosViewModel
import com.example.alldoccompose.ui.vm.SimilarPhotoViewModel
import com.example.alldoccompose.ui.vm.TrashPhotosViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun DuplicatePhotoScreen(
    navController: NavHostController,
    vm: DuplicatePhotoViewModel = koinViewModel(),
) {
    PhotoGroupScreen(
        navController = navController,
        viewModel = vm,
        defaultTitleRes = R.string.dup_photos,
        emptyMessageRes = R.string.no_duplicate_photos,
    )
}

@Composable
fun SimilarPhotoScreen(
    navController: NavHostController,
    vm: SimilarPhotoViewModel = koinViewModel(),
) {
    PhotoGroupScreen(
        navController = navController,
        viewModel = vm,
        defaultTitleRes = R.string.similar_photos,
        emptyMessageRes = R.string.no_similar_photos,
    )
}

@Composable
fun ScreenshotPhotosScreen(
    navController: NavHostController,
    vm: ScreenshotPhotosViewModel = koinViewModel(),
) {
    PhotoFlatListScreen(
        navController = navController,
        viewModel = vm,
        defaultTitleRes = R.string.screenshot_photos,
        emptyMessageRes = R.string.no_screenshot_photos,
    )
}

@Composable
fun TrashPhotosScreen(
    navController: NavHostController,
    vm: TrashPhotosViewModel = koinViewModel(),
) {
    PhotoFlatListScreen(
        navController = navController,
        viewModel = vm,
        defaultTitleRes = R.string.trash_photos,
        emptyMessageRes = R.string.no_trash_photos,
    )
}

@Composable
private fun PhotoGroupScreen(
    navController: NavHostController,
    viewModel: PhotoGroupViewModel,
    defaultTitleRes: Int,
    emptyMessageRes: Int,
    showKeepBestShots: Boolean = true,
) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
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
                    navController.navigateToDeletionSuccess(
                    deletedCount = result.deletedCount,
                    freedBytes = result.freedBytes,
                    callerRoute = NavRoute.RemoveDuplicateScreenRoute.route,
                )
                }
                onDone()
            }
        },
    )
}
