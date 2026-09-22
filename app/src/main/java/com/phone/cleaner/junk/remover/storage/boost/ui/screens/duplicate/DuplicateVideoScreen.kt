package com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.video.VideoGroupListScreen
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.DuplicateVideoViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun DuplicateVideoScreen(
    navController: NavHostController,
    vm: DuplicateVideoViewModel = koinViewModel(),
) {
    VideoGroupListScreen(
        navController = navController,
        viewModel = vm,
        defaultTitleRes = R.string.dup_videos,
        emptyMessageRes = R.string.no_duplicate_videos,
    )
}
