package com.phone.cleaner.junk.remover.storage.boost.ui.screens.video

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.AllVideosViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun AllVideosScreen(
    navController: NavHostController,
    vm: AllVideosViewModel = koinViewModel(),
) {
    VideoFlatListScreen(
        navController = navController,
        viewModel = vm,
        defaultTitleRes = R.string.all_videos,
        emptyMessageRes = R.string.no_videos_found,
    )
}
