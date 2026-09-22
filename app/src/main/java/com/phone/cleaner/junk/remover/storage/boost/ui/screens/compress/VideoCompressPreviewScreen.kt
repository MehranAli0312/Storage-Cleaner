package com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AnimatedButton
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.CustomCompressionSlider
import com.phone.cleaner.junk.remover.storage.boost.ui.common.MediaEmptyHint
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.popBackStackOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.components.CompressSizeSummary
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.components.HighlightedSummary
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.components.VideoCompressPreviewPlayer
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.components.VideoCompressProgressDialog
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.VideoCompressViewModel
import com.phone.cleaner.junk.remover.storage.boost.util.compressionSavingsRatio
import com.phone.cleaner.junk.remover.storage.boost.util.estimatedAfterCompression
import com.phone.cleaner.junk.remover.storage.boost.util.estimatedCompressionSavings
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import com.phone.cleaner.junk.remover.storage.boost.util.states.VideoCompressUiState
import com.phone.cleaner.junk.remover.storage.boost.util.states.compressProgressPercent
import com.example.common.showToast

@Composable
fun VideoCompressPreviewScreen(
    navController: NavHostController,
    vm: VideoCompressViewModel,
) {
    val context = LocalContext.current
    val selectedVideo by vm.selectedVideo.collectAsStateWithLifecycle()
    val uiState by vm.compressUiState.collectAsStateWithLifecycle()
    val compressionLevel by vm.compressionLevel.collectAsStateWithLifecycle()

    val videoBytes = selectedVideo?.sizeInBytes ?: 0L
    val totalSizeLabel = videoBytes.formatStorageSize()
    val savingsRatio = compressionLevel.compressionSavingsRatio()
    val savingsBytes = videoBytes.estimatedCompressionSavings(savingsRatio)
    val savingsLabel = savingsBytes.formatStorageSize()
    val compressedLabel = videoBytes.estimatedAfterCompression(savingsRatio).formatStorageSize()
    val isBusy = uiState is VideoCompressUiState.Compressing ||
            uiState is VideoCompressUiState.Saving
    val compressProgress = uiState.compressProgressPercent()
    var isOpeningSuccess by remember { mutableStateOf(false) }
    var isPreviewPlaying by remember { mutableStateOf(true) }

    if (compressProgress != null && !isOpeningSuccess) {
        VideoCompressProgressDialog(
            progress = compressProgress,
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
                    modifier = Modifier.bounceClick { navController.popBackStackOnClick() },
                )
            },
            menuItems = { },
        )

        HighlightedSummary(
            text = stringResource(R.string.great_save, savingsLabel),
            highlights = listOf(savingsLabel),
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, bottom = 15.dp, top = 20.dp),
        )

        when {
            selectedVideo == null -> MediaEmptyHint(modifier = Modifier.weight(1f))
            else -> {
                val video = selectedVideo!!
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    VideoCompressPreviewPlayer(
                        path = video.path,
                        playWhenReady = isPreviewPlaying && !isBusy,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        CompressSizeSummary(
                            label = stringResource(R.string.original),
                            value = totalSizeLabel,
                        )
                        CompressSizeSummary(
                            label = stringResource(R.string.compressed),
                            value = compressedLabel,
                            horizontalAlignment = Alignment.End,
                        )
                    }

                    CustomCompressionSlider(
                        value = compressionLevel,
                        onValueChange = { vm.setCompressionLevel(it) },
                        enabled = !isBusy,
                    )
                }
            }
        }

        AnimatedButton(
            enabled = selectedVideo != null && !isBusy,
            onClick = {
                isPreviewPlaying = false
                vm.compressVideo(context)
            },
        ) {
            Text(
                text = stringResource(R.string.start_compress),
                style = MaterialTheme.typography.titleMedium.copy(
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                ),
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}

