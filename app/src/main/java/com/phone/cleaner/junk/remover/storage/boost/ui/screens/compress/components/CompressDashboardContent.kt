package com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermission
import com.phone.cleaner.junk.remover.storage.boost.permission.LocalAppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.CompressDashboardKind
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.ContentModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.PhotoCompressViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.VideoCompressViewModel
import com.phone.cleaner.junk.remover.storage.boost.util.states.mediaItems

@Composable
fun CompressDashboardContent(
    contentModel: ContentModel,
    photoVm: PhotoCompressViewModel? = null,
    videoVm: VideoCompressViewModel? = null,
    onClick: () -> Unit = {},
) {
    val context = LocalContext.current
    val permissionUiState by LocalAppPermissionManager.current.uiState
        .collectAsStateWithLifecycle()
    // Re-keys the load when storage access flips, so the empty placeholder state is replaced by
    // real media as soon as the user comes back from the permission screen.
    val storageGranted = permissionUiState.isGranted(AppPermission.AllFilesAccess)

    when (contentModel.kind) {
        CompressDashboardKind.Photos -> {
            val vm = photoVm ?: return
            LaunchedEffect(vm, storageGranted) {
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
            LaunchedEffect(vm, storageGranted) {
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
