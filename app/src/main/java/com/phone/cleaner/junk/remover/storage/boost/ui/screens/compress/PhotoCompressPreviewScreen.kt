package com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress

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
import androidx.compose.foundation.layout.size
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
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.components.PhotoCompressPreviewImage
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.PhotoCompressViewModel
import com.phone.cleaner.junk.remover.storage.boost.util.compressionSavingsRatio
import com.phone.cleaner.junk.remover.storage.boost.util.estimatedAfterCompression
import com.phone.cleaner.junk.remover.storage.boost.util.estimatedCompressionSavings
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import com.phone.cleaner.junk.remover.storage.boost.util.states.PhotoCompressUiState
import com.example.common.showToast

@Composable
fun PhotoCompressPreviewScreen(
    navController: NavHostController,
    vm: PhotoCompressViewModel,
) {
    val context = LocalContext.current
    val selectedPhoto by vm.selectedPhoto.collectAsStateWithLifecycle()
    val uiState by vm.compressUiState.collectAsStateWithLifecycle()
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
    ) {
        AppBar(
            text = stringResource(R.string.photo_compressor),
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
            text = stringResource(
                R.string.great_save,
                savingsLabel,
            ),
            highlights = listOf(savingsLabel),
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, bottom = 15.dp, top = 20.dp),
        )

        when {
            selectedPhoto == null -> MediaEmptyHint(modifier = Modifier.weight(1f))
            else -> {
                val photo = selectedPhoto!!
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    ) {
                        PhotoCompressPreviewImage(path = photo.path)

                        if (isBusy) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.Black.copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                CircularProgressIndicator(color = AppMainColor)

                                Icon(
                                    painter = painterResource(R.drawable.ic_close),
                                    contentDescription = stringResource(R.string.close),
                                    tint = Color.White,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(12.dp)
                                        .size(20.dp)
                                        .bounceClick { vm.cancelCompression() },
                                )
                            }
                        }
                    }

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
        Spacer(modifier = Modifier.height(20.dp))
    }
}
