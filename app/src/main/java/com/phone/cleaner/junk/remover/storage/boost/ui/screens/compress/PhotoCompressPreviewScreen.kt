package com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.common.showToast
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.popBackStackOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.components.CompressPreviewLayout
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.components.CompressProgressDialog
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.components.PhotoCompressPreviewImage
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.PhotoCompressViewModel
import com.phone.cleaner.junk.remover.storage.boost.util.compressionSavingsRatio
import com.phone.cleaner.junk.remover.storage.boost.util.estimatedAfterCompression
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import com.phone.cleaner.junk.remover.storage.boost.util.states.PhotoCompressUiState

@Composable
fun PhotoCompressPreviewScreen(
    navController: NavHostController,
    vm: PhotoCompressViewModel,
) {
    val context = LocalContext.current
    val selectedPhoto by vm.selectedPhoto.collectAsStateWithLifecycle()
    val uiState by vm.compressUiState.collectAsStateWithLifecycle()
    val compressionLevel by vm.compressionLevel.collectAsStateWithLifecycle()

    val isBusy = uiState is PhotoCompressUiState.Compressing ||
            uiState is PhotoCompressUiState.Saving

    LaunchedEffect(uiState) {
        if (uiState is PhotoCompressUiState.Ready) {
            navController.navigate(NavRoute.PhotoCompressSuccessScreenRoute.route) {
                popUpTo(NavRoute.PhotoCompressPreviewScreenRoute.route) { inclusive = true }
            }
        }
    }

    LaunchedEffect(Unit) {
        vm.errors.collect {
            context.showToast(context.getString(R.string.save_photos_failed))
        }
    }

    if (uiState is PhotoCompressUiState.Compressing) {
        val photoBytes = selectedPhoto?.sizeInBytes ?: 0L
        CompressProgressDialog(
            progress = null,
            titleRes = R.string.compressing_photo,
            sizesLabel = stringResource(
                R.string.compress_progress_sizes,
                photoBytes.formatStorageSize(),
                photoBytes.estimatedAfterCompression(compressionLevel.compressionSavingsRatio()).formatStorageSize(),
            ),
            onCancel = { vm.cancelCompression() },
        )
    }

    CompressPreviewLayout(
        title = stringResource(R.string.photo_compressor),
        file = selectedPhoto,
        compressionLevel = compressionLevel,
        isBusy = isBusy,
        onBack = { navController.popBackStackOnClick() },
        onLevelSelected = { vm.setCompressionLevel(it) },
        onCompress = { vm.compressPhoto(context) },
    ) { photo, _ ->
        PhotoCompressPreviewImage(path = photo.path, compressionLevel = compressionLevel)
    }
}
