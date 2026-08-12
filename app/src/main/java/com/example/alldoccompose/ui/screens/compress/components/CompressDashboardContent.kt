package com.example.alldoccompose.ui.screens.compress.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.alldoccompose.ui.screens.compress.CompressDashboardKind
import com.example.alldoccompose.ui.screens.compress.ContentModel
import com.example.alldoccompose.ui.vm.PhotoCompressViewModel
import com.example.alldoccompose.ui.vm.VideoCompressViewModel
import com.example.alldoccompose.util.states.mediaItems

@Composable
fun CompressDashboardContent(
    contentModel: ContentModel,
    photoVm: PhotoCompressViewModel? = null,
    videoVm: VideoCompressViewModel? = null,
    onClick: () -> Unit = {},
) {
    val context = LocalContext.current

    when (contentModel.kind) {
        CompressDashboardKind.Photos -> {
            val vm = photoVm ?: return
            LaunchedEffect(vm) {
                vm.loadImages(context)
            }
            val state by vm.imagesState.collectAsStateWithLifecycle()
            CompressDashboardContentBody(
                contentModel = contentModel,
                items = state.mediaItems(),
                onClick = onClick,
            )
        }

        CompressDashboardKind.Videos -> {
            val vm = videoVm ?: return
            LaunchedEffect(vm) {
                vm.loadVideos(context)
            }
            val state by vm.videosState.collectAsStateWithLifecycle()
            CompressDashboardContentBody(
                contentModel = contentModel,
                items = state.mediaItems(),
                onClick = onClick,
            )
        }
    }
}
