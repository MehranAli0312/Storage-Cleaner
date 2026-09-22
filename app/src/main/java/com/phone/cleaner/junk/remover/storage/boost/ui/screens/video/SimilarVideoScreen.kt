package com.phone.cleaner.junk.remover.storage.boost.ui.screens.video

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.SimilarVideoViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun SimilarVideoScreen(
    navController: NavHostController,
    vm: SimilarVideoViewModel = koinViewModel(),
) {
    VideoGroupListScreen(
        navController = navController,
        viewModel = vm,
        defaultTitleRes = R.string.similar_videos,
        emptyMessageRes = R.string.no_similar_videos,
    )
}
