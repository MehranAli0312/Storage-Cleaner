package com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.components

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.os.ConfigurationCompat
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AnimatedButton
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.MediaEmptyHint
import com.phone.cleaner.junk.remover.storage.boost.ui.common.SectionTitle
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.models.CompressQualityLevel
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.models.shortDateLabel
import com.phone.cleaner.junk.remover.storage.boost.util.compressionSavingsRatio
import com.phone.cleaner.junk.remover.storage.boost.util.estimatedAfterCompression
import com.phone.cleaner.junk.remover.storage.boost.util.estimatedCompressionSavings
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import java.util.Locale

@Composable
internal fun CompressPreviewLayout(
    title: String,
    file: MediaFile?,
    compressionLevel: Int,
    isBusy: Boolean,
    overlayFileInfo: Boolean,
    onBack: () -> Unit,
    onLevelSelected: (Int) -> Unit,
    onCompress: () -> Unit,
    preview: @Composable BoxScope.(MediaFile) -> Unit,
) {
    val locale = ConfigurationCompat.getLocales(LocalConfiguration.current)[0] ?: Locale.getDefault()
    val originalBytes = file?.sizeInBytes ?: 0L
    val ratio = compressionLevel.compressionSavingsRatio()
    val compressedBytes = originalBytes.estimatedAfterCompression(ratio)
    val savingsLabel = originalBytes.estimatedCompressionSavings(ratio).formatStorageSize()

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

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            CompressPreviewCard(
                name = file.name,
                meta = stringResource(
                    R.string.wa_group_meta,
                    originalBytes.formatStorageSize(),
                    shortDateLabel(file.dateModified, locale),
                ),
                overlayInfo = overlayFileInfo,
            ) {
                preview(file)
            }
            Spacer(modifier = Modifier.height(12.dp))
            CompressResultCard(
                originalBytes = originalBytes,
                compressedBytes = compressedBytes,
            )
            Spacer(modifier = Modifier.height(4.dp))
            SectionTitle(title = stringResource(R.string.compress_level_title))
            Spacer(modifier = Modifier.height(10.dp))
            CompressQualitySelector(
                selected = CompressQualityLevel.fromSliderValue(compressionLevel),
                onSelect = { onLevelSelected(it.sliderValue) },
                enabled = !isBusy,
            )
        }

        AnimatedButton(
            enabled = !isBusy,
            onClick = onCompress,
        ) {
            Text(
                text = stringResource(R.string.compress_cta, savingsLabel),
                style = MaterialTheme.typography.titleMedium.copy(
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                ),
                maxLines = 1,
            )
        }
        Text(
            text = stringResource(R.string.compress_original_safe),
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, bottom = 16.dp),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
            textAlign = TextAlign.Center,
        )
    }
}
