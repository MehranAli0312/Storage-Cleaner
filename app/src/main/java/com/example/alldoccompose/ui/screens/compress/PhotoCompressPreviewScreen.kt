package com.example.alldoccompose.ui.screens.compress

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.alldoccompose.R
import com.example.alldoccompose.ui.common.AnimatedButton
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.CustomCompressionSlider
import com.example.alldoccompose.ui.common.MediaEmptyHint
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.graph.NavRoute
import com.example.alldoccompose.ui.screens.compress.components.HighlightedSummary
import com.example.alldoccompose.ui.theme.AppMainColor
import com.example.alldoccompose.ui.theme.AppTheme
import com.example.alldoccompose.ui.vm.PhotoCompressViewModel
import com.example.alldoccompose.util.compressionSavingsRatio
import com.example.alldoccompose.util.estimatedAfterCompression
import com.example.alldoccompose.util.estimatedCompressionSavings
import com.example.alldoccompose.util.formatStorageSize
import com.example.alldoccompose.util.states.PhotoCompressUiState
import com.example.common.showToast
import java.io.File

@Composable
fun PhotoCompressPreviewScreen(
    navController: NavHostController,
    vm: PhotoCompressViewModel,
) {
    val context = LocalContext.current
    val selectedPhoto by vm.selectedPhoto.collectAsStateWithLifecycle()
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val compressionLevel by vm.compressionLevel.collectAsStateWithLifecycle()

    val photoBytes = selectedPhoto?.sizeInBytes ?: 0L
    val totalSizeLabel = photoBytes.formatStorageSize()
    val savingsRatio = compressionLevel.compressionSavingsRatio()
    val savingsBytes = photoBytes.estimatedCompressionSavings(savingsRatio)
    val savingsLabel = savingsBytes.formatStorageSize()
    val compressedLabel = photoBytes.estimatedAfterCompression(savingsRatio).formatStorageSize()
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
    ) {
        AppBar(
            text = stringResource(R.string.photo_compressor),
            mContainerColor = Color.Transparent,
            navItem = {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.bounceClick { navController.popBackStack() },
                )
            },
            menuItems = { },
        )

        HighlightedSummary(
            text = stringResource(
                R.string.great_save,
                savingsLabel,
            ),
            highlights = listOf(savingsLabel),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
        )

        when {
            selectedPhoto == null -> MediaEmptyHint(modifier = Modifier.weight(1f))
            else -> {
                val photo = selectedPhoto!!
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
                        PreviewImage(path = photo.path)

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
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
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
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
                                )
                            )
                            Text(
                                text = compressedLabel,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = AppMainColor,
                                    fontWeight = FontWeight.SemiBold,
                                )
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
            cornerRadius = 12.dp,
            enabled = selectedPhoto != null && !isBusy,
            onClick = {
                vm.compressPhoto(context)
            },
        ) {
            Text(
                text = stringResource(
                    R.string.start_compress
                ),
                style = MaterialTheme.typography.titleMedium.copy(
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                ),
            )
        }
    }
}


@Composable
private fun PreviewImage(path: String) {
    AsyncImage(
        model = ImageRequest.Builder(LocalContext.current)
            .data(File(path))
            .crossfade(true)
            .build(),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(12.dp))
            .background(AppTheme.extendedColors.mediaPlaceholder, RoundedCornerShape(12.dp)),
    )
}
