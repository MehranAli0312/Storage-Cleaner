package com.phone.cleaner.junk.remover.storage.boost.ui.screens.video

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.ScreenRecordingsViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun ScreenRecordingsScreen(
    navController: NavHostController,
    vm: ScreenRecordingsViewModel = koinViewModel(),
) {
    VideoFlatListScreen(
        navController = navController,
        viewModel = vm,
        defaultTitleRes = R.string.screen_recordings,
        emptyMessageRes = R.string.no_screen_recordings,
    )
}
