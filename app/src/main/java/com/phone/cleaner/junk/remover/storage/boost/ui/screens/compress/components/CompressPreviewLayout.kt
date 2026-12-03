package com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.components

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AnimatedButton
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.MediaEmptyHint
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.models.CompressQualityLevel
import com.phone.cleaner.junk.remover.storage.boost.util.compressionSavingsRatio
import com.phone.cleaner.junk.remover.storage.boost.util.estimatedAfterCompression

@Composable
internal fun CompressPreviewLayout(
    title: String,
    file: MediaFile?,
    compressionLevel: Int,
    isBusy: Boolean,
    onBack: () -> Unit,
    onLevelSelected: (Int) -> Unit,
    onCompress: () -> Unit,
    showSizeOverlayFade: Boolean = true,
    preview: @Composable BoxScope.(file: MediaFile, sizeOverlayHeightPx: Int) -> Unit,
) {
    val originalBytes = file?.sizeInBytes ?: 0L
    val ratio = compressionLevel.compressionSavingsRatio()
    val compressedBytes = originalBytes.estimatedAfterCompression(ratio)

    Column(modifier = Modifier.fillMaxSize()) {
        AppBar(
            text = title,
            navItem = {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.bounceClick(onClick = onBack),
                )
            },
            menuItems = { },
        )

        if (file == null) {
            MediaEmptyHint(modifier = Modifier.weight(1f))
            return@Column
        }

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter,
        ) {
            val previewHeight = minOf(
                (maxHeight - 196.dp).coerceAtLeast(200.dp),
                ((maxWidth - 32.dp) * 1.12f).coerceIn(200.dp, 460.dp),
            )
            val selectedLevel = CompressQualityLevel.fromSliderValue(compressionLevel)

            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                CompressPreviewPresets(
                    previewHeight = previewHeight,
                    originalBytes = originalBytes,
                    estimatedBytes = compressedBytes,
                    selected = selectedLevel,
                    enabled = !isBusy,
                    showSizeOverlayFade = showSizeOverlayFade,
                    onSelect = { onLevelSelected(it.sliderValue) },
                ) { sizeOverlayHeightPx ->
                    preview(file, sizeOverlayHeightPx)
                }

                Spacer(Modifier.height(10.dp))

                AnimatedButton(
                    enabled = !isBusy,
                    horizontal = 0.dp,
                    onClick = onCompress,
                ) {
                    Text(
                        text = stringResource(R.string.compress),
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                        ),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
