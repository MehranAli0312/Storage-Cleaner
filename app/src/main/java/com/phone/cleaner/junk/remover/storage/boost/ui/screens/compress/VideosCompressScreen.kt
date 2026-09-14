package com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.MediaEmptyHint
import com.phone.cleaner.junk.remover.storage.boost.ui.common.MediaGridShimmer
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.acceptNavigationClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.components.CompressMediaItem
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.VideoCompressViewModel
import com.phone.cleaner.junk.remover.storage.boost.util.states.MediaLoadingState
import com.phone.cleaner.junk.remover.storage.boost.util.states.mediaItems

@Composable
fun VideosCompressScreen(
    navController: NavHostController,
    vm: VideoCompressViewModel,
) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        vm.loadVideos(context)
    }

    val state by vm.videosState.collectAsStateWithLifecycle()
    val allItems = state.mediaItems()
    val isLoading = state is MediaLoadingState.Loading || state is MediaLoadingState.Idle

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        AppBar(
            text = stringResource(R.string.video_compressor),
            navItem = {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.bounceClick { navController.popBackStack() },
                )
            },
            menuItems = { },
        )

        when {
            isLoading -> MediaGridShimmer(modifier = Modifier.weight(1f))
            allItems.isEmpty() -> MediaEmptyHint(modifier = Modifier.weight(1f))
            else -> CompressMediaItem(
                modifier = Modifier.weight(1f),
                cell = 2,
                items = allItems,
                onItemClick = { video ->
                    if (navController.acceptNavigationClick()) {
                        vm.selectVideo(video)
                        navController.navigate(NavRoute.VideoCompressPreviewScreenRoute.route)
                    }
                },
            )
        }
    }
}

