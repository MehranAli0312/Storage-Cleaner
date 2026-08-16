package com.example.alldoccompose.ui.screens.compress

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.alldoccompose.R
import com.example.alldoccompose.ui.common.AnimatedButton
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.CustomCompressionSlider
import com.example.alldoccompose.ui.common.MediaEmptyHint
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.graph.NavRoute
import com.example.alldoccompose.ui.screens.compress.components.HighlightedSummary
import com.example.alldoccompose.ui.screens.compress.components.VideoCompressPreviewPlayer
import com.example.alldoccompose.ui.theme.AppMainColor
import com.example.alldoccompose.ui.vm.VideoCompressViewModel
import com.example.alldoccompose.util.compressionSavingsRatio
import com.example.alldoccompose.util.estimatedAfterCompression
import com.example.alldoccompose.util.estimatedCompressionSavings
import com.example.alldoccompose.util.formatStorageSize
import com.example.alldoccompose.util.states.VideoCompressUiState
import com.example.common.showToast

@Composable
fun VideoCompressPreviewScreen(
    navController: NavHostController,
    vm: VideoCompressViewModel,
) {
    val context = LocalContext.current
    val selectedVideo by vm.selectedVideo.collectAsStateWithLifecycle()
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val compressionLevel by vm.compressionLevel.collectAsStateWithLifecycle()

    val videoBytes = selectedVideo?.sizeInBytes ?: 0L
    val totalSizeLabel = videoBytes.formatStorageSize()
    val savingsRatio = compressionLevel.compressionSavingsRatio()
    val savingsBytes = videoBytes.estimatedCompressionSavings(savingsRatio)
    val savingsLabel = savingsBytes.formatStorageSize()
    val compressedLabel = videoBytes.estimatedAfterCompression(savingsRatio).formatStorageSize()
    val isBusy = uiState is VideoCompressUiState.Compressing ||
        uiState is VideoCompressUiState.Saving

    LaunchedEffect(uiState) {
        if (uiState is VideoCompressUiState.Ready) {
            navController.navigate(NavRoute.VideoCompressSuccessScreenRoute.route) {
                popUpTo(NavRoute.VideoCompressPreviewScreenRoute.route) { inclusive = true }
            }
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
            mContainerColor = Color.Transparent,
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

        HighlightedSummary(
            text = stringResource(R.string.great_save, savingsLabel),
            highlights = listOf(savingsLabel),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
        )

        when {
            selectedVideo == null -> MediaEmptyHint(modifier = Modifier.weight(1f))
            else -> {
                val video = selectedVideo!!
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                    ) {
                        VideoCompressPreviewPlayer(
                            path = video.path,
                            modifier = Modifier.fillMaxSize(),
                        )

                        if (isBusy) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.Black.copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                CircularProgressIndicator(color = AppMainColor)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.wrapContentSize()) {
                            Text(
                                text = stringResource(R.string.original),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                                ),
                            )
                            Text(
                                text = totalSizeLabel,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = AppMainColor,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                            )
                        }
                        Column(modifier = Modifier.wrapContentSize()) {
                            Text(
                                text = stringResource(R.string.compressed),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                                ),
                            )
                            Text(
                                text = compressedLabel,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = AppMainColor,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                            )
                        }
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
            onClick = { vm.compressVideo(context) },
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

