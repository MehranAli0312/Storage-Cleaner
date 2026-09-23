package com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.components.MediaGroupScreenHost
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models.MediaGroupKind
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.BlurPhotoViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.DuplicatePhotoViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.ScreenshotPhotosViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.SimilarPhotoViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.TrashPhotosViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun DuplicatePhotoScreen(
    navController: NavHostController,
    vm: DuplicatePhotoViewModel = koinViewModel(),
) {
    MediaGroupScreenHost(
        navController = navController,
        viewModel = vm,
        kind = MediaGroupKind.PHOTO,
        defaultTitleRes = R.string.dup_photos,
        emptyMessageRes = R.string.no_duplicate_photos,
    )
}

@Composable
fun SimilarPhotoScreen(
    navController: NavHostController,
    vm: SimilarPhotoViewModel = koinViewModel(),
) {
    MediaGroupScreenHost(
        navController = navController,
        viewModel = vm,
        kind = MediaGroupKind.PHOTO,
        defaultTitleRes = R.string.similar_photos,
        emptyMessageRes = R.string.no_similar_photos,
    )
}

@Composable
fun BlurPhotosScreen(
    navController: NavHostController,
    vm: BlurPhotoViewModel = koinViewModel(),
) {
    PhotoFlatListScreen(
        navController = navController,
        viewModel = vm,
        defaultTitleRes = R.string.blur_photos,
        emptyMessageRes = R.string.no_blur_photos,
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
        defaultTitleRes = R.string.screenshot,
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
