package com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress

import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.util.UnstableApi
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.acceptNavigationClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.components.CompressSuccessContent
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.components.VideoCompressPreviewPlayer
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.VideoCompressViewModel
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import com.phone.cleaner.junk.remover.storage.boost.util.states.VideoCompressUiState
import com.phone.cleaner.junk.remover.storage.boost.util.states.activeCompressedVideo
import com.example.common.showToast

@OptIn(UnstableApi::class)
@Composable
fun VideoCompressSuccessScreen(
    navController: NavHostController,
    vm: VideoCompressViewModel,
) {
    val context = LocalContext.current
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val compressedVideo = uiState.activeCompressedVideo()
    val isSaving = uiState is VideoCompressUiState.Saving

    val savedLabel = compressedVideo
        ?.let { vm.savedBytes(it).formatStorageSize() }
        .orEmpty()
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
                vm.clearSelection()
            }

            else -> Unit
        }
    }

    BackHandler(enabled = !isSaving) {
        navigateToCompressDashboard()
        vm.clearSelection()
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
        savedLabel = savedLabel,
        isSaving = isSaving,
        deleteOriginalLabel = stringResource(R.string.delete_original_video),
        preview = {
            if (previewPath != null) {
                VideoCompressPreviewPlayer(
                    path = previewPath,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(302.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            MaterialTheme.colorScheme.secondaryContainer,
                            RoundedCornerShape(12.dp),
                        ),
                    playWhenReady = true,
                    useControls = true,
                )
            }
        },
        onKeepBoth = { vm.saveCompressed(context, deleteOriginal = false) },
        onDeleteOriginal = { vm.saveCompressed(context, deleteOriginal = true) },
        back = {
            if (navController.acceptNavigationClick()) {
                navigateToCompressDashboard()
                vm.clearSelection()
            }
        }
    )
}
