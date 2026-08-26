package com.example.alldoccompose.ui.screens.compress.components

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.alldoccompose.R
import com.example.alldoccompose.domain.models.MediaFile
import com.example.alldoccompose.ui.common.AnimatedButton
import com.example.alldoccompose.ui.common.click
import com.example.alldoccompose.ui.screens.compress.ContentModel
import com.example.alldoccompose.ui.theme.AppTheme
import com.example.alldoccompose.util.estimatedAfterCompression
import com.example.alldoccompose.util.estimatedCompressionSavings
import com.example.alldoccompose.util.formatStorageSize
import java.io.File

@Composable
internal fun CompressDashboardContentBody(
    contentModel: ContentModel,
    items: List<MediaFile>,
    onClick: () -> Unit,
) {
    val totalBytes = items.sumOf { it.sizeInBytes }
    val originalLabel = totalBytes.formatStorageSize()
    val afterLabel = totalBytes.estimatedAfterCompression().formatStorageSize()
    val savingsLabel = totalBytes.estimatedCompressionSavings().formatStorageSize()
    val previewPath = items.firstOrNull()?.path

    Column(modifier = Modifier.fillMaxWidth()) {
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
                badgeText = stringResource(R.string.before),
                badgeColor = MaterialTheme.colorScheme.primary,
                label = stringResource(R.string.original),
                sizeLabel = originalLabel,
                onClick = onClick,
            )
            CompressComparisonTile(
                path = previewPath,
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
private fun RowScope.CompressComparisonTile(
    path: String?,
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
            CompressDashboardPreviewImage(path = path)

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
internal fun CompressDashboardPreviewImage(path: String?) {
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
        Image(
            painter = painterResource(R.drawable.place_image),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
    }
}
