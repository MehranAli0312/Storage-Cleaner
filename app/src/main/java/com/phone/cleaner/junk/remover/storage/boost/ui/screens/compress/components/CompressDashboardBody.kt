package com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AnimatedButton
import com.phone.cleaner.junk.remover.storage.boost.ui.common.BoxCard
import com.phone.cleaner.junk.remover.storage.boost.ui.common.PlaceHolder
import com.phone.cleaner.junk.remover.storage.boost.ui.common.click
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.CompressDashboardKind
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.ContentModel
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.models.CompressDashboardCardState
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.components.duplicate.commonShape
import com.phone.cleaner.junk.remover.storage.boost.util.estimatedAfterCompression
import com.phone.cleaner.junk.remover.storage.boost.util.estimatedCompressionSavings
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import kotlinx.coroutines.delay
import java.io.File

private const val ScanSpinnerTimeoutMillis = 15_000L

@Composable
internal fun CompressDashboardContentBody(
    contentModel: ContentModel,
    cardState: CompressDashboardCardState,
    onClick: () -> Unit,
) {
    val placeholder = when (contentModel.kind) {
        CompressDashboardKind.Videos -> R.drawable.place_video
        CompressDashboardKind.Photos -> R.drawable.place_image
    }
    val previewPath = (cardState as? CompressDashboardCardState.Ready)?.thumbnailPath
    val originalLabel = dashboardSizeLabel(cardState, original = true)
    val afterLabel = dashboardSizeLabel(cardState, original = false)
    val savingsLabel = dashboardSavingsLabel(cardState)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(commonShape())
            .background(MaterialTheme.colorScheme.secondaryContainer).padding(10.dp)
    ) {
        Text(
            text = contentModel.title,
            style = MaterialTheme.typography.titleSmall.copy(
                color = MaterialTheme.colorScheme.onBackground,
            ),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            CompressComparisonTile(
                path = previewPath,
                placeholder = placeholder,
                showSpinner = cardState is CompressDashboardCardState.Loading,
                showRetry = cardState is CompressDashboardCardState.Retry,
                badgeText = stringResource(R.string.before),
                badgeColor = MaterialTheme.colorScheme.primary,
                label = stringResource(R.string.original),
                sizeLabel = originalLabel,
                onClick = onClick,
            )
            CompressComparisonTile(
                path = previewPath,
                placeholder = placeholder,
                showSpinner = cardState is CompressDashboardCardState.Loading,
                showRetry = cardState is CompressDashboardCardState.Retry,
                badgeText = stringResource(R.string.after),
                badgeColor = MaterialTheme.colorScheme.tertiary,
                label = stringResource(R.string.pixel_perfect),
                sizeLabel = afterLabel,
                onClick = onClick,
            )
        }

        AnimatedButton(
            horizontal = 0.dp,
            onClick = onClick,
        ) {
            Text(
                text = stringResource(R.string.compress_save, savingsLabel),
                style = MaterialTheme.typography.titleMedium.copy(
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                ),
            )
        }
    }
}

@Composable
private fun dashboardSizeLabel(
    cardState: CompressDashboardCardState,
    original: Boolean,
): String = when (cardState) {
    is CompressDashboardCardState.Ready -> {
        val bytes = if (original) {
            cardState.totalSizeBytes
        } else {
            cardState.totalSizeBytes.estimatedAfterCompression()
        }
        bytes.formatStorageSize()
    }

    is CompressDashboardCardState.Loading -> stringResource(R.string.scanning)

    is CompressDashboardCardState.Retry -> stringResource(R.string.speed_test_try_again)

    is CompressDashboardCardState.Empty,
    is CompressDashboardCardState.Locked,
        -> 0L.formatStorageSize()
}

@Composable
private fun dashboardSavingsLabel(cardState: CompressDashboardCardState): String =
    when (cardState) {
        is CompressDashboardCardState.Ready ->
            cardState.totalSizeBytes.estimatedCompressionSavings().formatStorageSize()

        is CompressDashboardCardState.Loading -> stringResource(R.string.scanning)

        is CompressDashboardCardState.Retry -> stringResource(R.string.speed_test_try_again)

        is CompressDashboardCardState.Empty,
        is CompressDashboardCardState.Locked,
            -> 0L.formatStorageSize()
    }

@Composable
private fun RowScope.CompressComparisonTile(
    path: String?,
    @DrawableRes placeholder: Int,
    showSpinner: Boolean,
    showRetry: Boolean,
    badgeText: String,
    badgeColor: Color,
    label: String,
    sizeLabel: String,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .weight(1f)
            .click(onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp)
                .clip(RoundedCornerShape(12.dp))
        ) {
            CompressDashboardPreviewImage(
                path = path,
                placeholder = placeholder,
                showSpinner = showSpinner,
                showRetry = showRetry,
            )

            Box(
                modifier = Modifier
                    .padding(10.dp)
                    .align(Alignment.TopStart)
                    .clip(RoundedCornerShape(60.dp))
                    .background(badgeColor.copy(alpha = 0.5f))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.sp,
                    ),
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall.copy(
                    color = MaterialTheme.colorScheme.onBackground,
                ),
            )
            Text(
                text = sizeLabel,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Normal,
                ),
            )
        }
    }
}

@Composable
internal fun CompressDashboardPreviewImage(
    path: String?,
    @DrawableRes placeholder: Int = R.drawable.place_image,
    showSpinner: Boolean = false,
    showRetry: Boolean = false,
) {
    var spinnerVisible by remember { mutableStateOf(showSpinner) }

    LaunchedEffect(showSpinner) {
        if (!showSpinner) {
            spinnerVisible = false
            return@LaunchedEffect
        }
        spinnerVisible = true
        delay(ScanSpinnerTimeoutMillis)
        spinnerVisible = false
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (path != null) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(File(path))
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        } else {
            BoxCard(spinnerVisible, Modifier.fillMaxSize()) {
                PlaceHolder(placeholder)
            }
            if (showRetry) {
                Icon(
                    painter = painterResource(R.drawable.ic_try_again),
                    contentDescription = stringResource(R.string.speed_test_try_again),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(9.dp)
                        .size(16.dp),
                )
            }
        }
    }
}
