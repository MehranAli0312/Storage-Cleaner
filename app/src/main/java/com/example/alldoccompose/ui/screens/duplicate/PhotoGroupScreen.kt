package com.example.alldoccompose.ui.screens.duplicate

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import com.example.alldoccompose.R
import com.example.alldoccompose.ui.screens.duplicate.components.PhotoGroupScreenHost
import com.example.alldoccompose.ui.vm.DuplicatePhotoViewModel
import com.example.alldoccompose.ui.vm.ScreenshotPhotosViewModel
import com.example.alldoccompose.ui.vm.SimilarPhotoViewModel
import com.example.alldoccompose.ui.vm.TrashPhotosViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun DuplicatePhotoScreen(
    navController: NavHostController,
    vm: DuplicatePhotoViewModel = koinViewModel(),
) {
    PhotoGroupScreenHost(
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
    PhotoGroupScreenHost(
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
