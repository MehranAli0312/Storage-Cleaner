package com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.common.showToast
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.popBackStackOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.bottomSheet.PremiumFeatureGateDialog
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.bottomSheet.rememberPremiumFeatureGate
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.components.CompressPreviewLayout
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.components.CompressProgressDialog
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.components.VideoCompressPreviewPlayer
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.VideoCompressViewModel
import com.phone.cleaner.junk.remover.storage.boost.util.compressionSavingsRatio
import com.phone.cleaner.junk.remover.storage.boost.util.estimatedAfterCompression
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import com.phone.cleaner.junk.remover.storage.boost.util.states.VideoCompressUiState
import com.phone.cleaner.junk.remover.storage.boost.util.states.compressProgressPercent

@Composable
fun VideoCompressPreviewScreen(
    navController: NavHostController,
    vm: VideoCompressViewModel,
) {
    val context = LocalContext.current
    val selectedVideo by vm.selectedVideo.collectAsStateWithLifecycle()
    val uiState by vm.compressUiState.collectAsStateWithLifecycle()
    val compressionLevel by vm.compressionLevel.collectAsStateWithLifecycle()

    val isBusy = uiState is VideoCompressUiState.Compressing ||
            uiState is VideoCompressUiState.Saving
    val compressProgress = uiState.compressProgressPercent()
    var isOpeningSuccess by remember { mutableStateOf(false) }
    var isPreviewPlaying by remember { mutableStateOf(true) }
    val premiumFeatureGate = rememberPremiumFeatureGate()

    PremiumFeatureGateDialog(
        gate = premiumFeatureGate,
        onGoPremiumClick = { navController.navigateOnClick(NavRoute.ProScreenRoute.route) },
    )

    if (compressProgress != null && !isOpeningSuccess) {
        val videoBytes = selectedVideo?.sizeInBytes ?: 0L
        CompressProgressDialog(
            progress = compressProgress,
            titleRes = R.string.compressing_video,
            sizesLabel = stringResource(
                R.string.compress_progress_sizes,
                videoBytes.formatStorageSize(),
                videoBytes.estimatedAfterCompression(compressionLevel.compressionSavingsRatio()).formatStorageSize(),
            ),
            onCompleted = {
                isOpeningSuccess = true
                navController.navigate(NavRoute.VideoCompressSuccessScreenRoute.route) {
                    popUpTo(NavRoute.VideoCompressPreviewScreenRoute.route) { inclusive = true }
                }
            },
            onCancel = {
                vm.cancelCompression()
                isPreviewPlaying = true
            },
        )
    }

    LaunchedEffect(isBusy) {
        if (isBusy) {
            isPreviewPlaying = false
        }
    }

    LaunchedEffect(Unit) {
        vm.errors.collect {
            context.showToast(context.getString(R.string.save_videos_failed))
        }
    }

    CompressPreviewLayout(
        title = stringResource(R.string.video_compressor),
        file = selectedVideo,
        compressionLevel = compressionLevel,
        isBusy = isBusy,
        overlayFileInfo = false,
        onBack = { navController.popBackStackOnClick() },
        onLevelSelected = { vm.setCompressionLevel(it) },
        onCompress = {
            premiumFeatureGate.runUnlocked {
                isPreviewPlaying = false
                vm.compressVideo(context)
            }
        },
    ) { video ->
        VideoCompressPreviewPlayer(
            path = video.path,
            playWhenReady = isPreviewPlaying && !isBusy,
            modifier = Modifier.fillMaxSize(),
        )
    }
}
