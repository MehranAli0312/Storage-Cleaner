package com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.common.showToast
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.acceptNavigationClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.components.CompressSuccessContent
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.VideoCompressViewModel
import com.phone.cleaner.junk.remover.storage.boost.util.states.VideoCompressUiState
import com.phone.cleaner.junk.remover.storage.boost.util.states.activeCompressedVideo
import java.io.File

@Composable
fun VideoCompressSuccessScreen(
    navController: NavHostController,
    vm: VideoCompressViewModel,
) {
    val context = LocalContext.current
    val uiState by vm.compressUiState.collectAsStateWithLifecycle()
    val compressedVideo = uiState.activeCompressedVideo()
    val isSaving = uiState is VideoCompressUiState.Saving

    val previewPath = compressedVideo?.compressedPath

    fun navigateToCompressDashboard() {
        navController.navigate(NavRoute.CompressDashboardScreenRoute.route) {
            popUpTo(NavRoute.CompressDashboardScreenRoute.route) { inclusive = false }
            launchSingleTop = true
        }
    }

    LaunchedEffect(uiState) {
        when (uiState) {
            is VideoCompressUiState.Saved -> {
                navigateToCompressDashboard()
                vm.clearCompressSelection()
            }

            else -> Unit
        }
    }

    BackHandler(enabled = !isSaving) {
        navigateToCompressDashboard()
        vm.clearCompressSelection()
    }

    LaunchedEffect(compressedVideo, uiState) {
        if (
            compressedVideo == null &&
            uiState !is VideoCompressUiState.Saving &&
            uiState !is VideoCompressUiState.Saved &&
            uiState !is VideoCompressUiState.Idle
        ) {
            navController.popBackStack()
        }
    }

    LaunchedEffect(Unit) {
        vm.errors.collect {
            context.showToast(context.getString(R.string.save_videos_failed))
        }
    }

    if (compressedVideo == null && !isSaving) {
        return
    }

    CompressSuccessContent(
        originalBytes = compressedVideo?.original?.sizeInBytes ?: 0L,
        compressedBytes = compressedVideo?.compressedSizeBytes ?: 0L,
        isSaving = isSaving,
        deleteOriginalLabel = stringResource(R.string.delete_original_video),
        thumbnail = {
            if (previewPath != null) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(File(previewPath))
                        .crossfade(true)
                        .build(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        },
        onKeepBoth = { vm.saveCompressed(context, deleteOriginal = false) },
        onDeleteOriginal = { vm.saveCompressed(context, deleteOriginal = true) },
        onClose = {
            if (navController.acceptNavigationClick()) {
                navigateToCompressDashboard()
                vm.clearCompressSelection()
            }
        },
    )
}
