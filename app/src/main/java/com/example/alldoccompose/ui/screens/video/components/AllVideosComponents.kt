package com.example.alldoccompose.ui.screens.video.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.alldoccompose.R
import com.example.alldoccompose.domain.models.MediaFile
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.theme.AppTheme
import com.example.alldoccompose.util.formatStorageSize
import java.io.File

@Composable
internal fun AllVideosList(
    modifier: Modifier = Modifier,
    videos: List<MediaFile>,
    selectedPaths: Set<String>,
    onToggle: (String) -> Unit,
    onPlay: (String) -> Unit,
) {
    val totalSize = videos.sumOf { it.sizeInBytes }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    ) {
        item(key = "header") {
            Text(
                text = stringResource(
                    R.string.n_videos_total,
                    videos.size,
                    totalSize.formatStorageSize(),
                ),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                ),
                modifier = Modifier.padding(bottom = 10.dp),
            )
        }

        val rows = videos.chunked(3)
        items(rows.size, key = { "row_$it" }) { rowIndex ->
            AllVideosRow(
                files = rows[rowIndex],
                selectedPaths = selectedPaths,
                onToggle = onToggle,
                onPlay = onPlay,
            )
            Spacer(Modifier.size(12.dp))
        }
    }
}

@Composable
internal fun AllVideosRow(
    files: List<MediaFile>,
    selectedPaths: Set<String>,
    onToggle: (String) -> Unit,
    onPlay: (String) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        files.forEach { file ->
            AllVideoThumbnail(
                modifier = Modifier.weight(1f),
                file = file,
                isSelected = file.path in selectedPaths,
                onToggle = { onToggle(file.path) },
                onPlay = { onPlay(file.path) },
            )
        }
        repeat(3 - files.size) {
            Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
internal fun AllVideoThumbnail(
    modifier: Modifier = Modifier,
    file: MediaFile,
    isSelected: Boolean,
    onToggle: () -> Unit,
    onPlay: () -> Unit,
) {
    Column(modifier = modifier.bounceClick(onClick = onToggle)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(10.dp))
                .background(AppTheme.extendedColors.mediaPlaceholder),
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(File(file.path))
                    .crossfade(true)
                    .build(),
                contentDescription = file.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Image(
                painter = painterResource(R.drawable.ic_video_play),
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.Center)
                    .bounceClick { onPlay() },
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = file.sizeInBytes.formatStorageSize(),
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Checkbox(
                checked = isSelected,
                onCheckedChange = { onToggle() },
                checkmarkStroke = Stroke(5f),
                outlineStroke = Stroke(5f),
                modifier = Modifier.size(20.dp),
                colors = CheckboxDefaults.colors(
                    checkmarkColor = Color.White,
                    checkedColor = MaterialTheme.colorScheme.primary,
                    uncheckedColor = AppTheme.extendedColors.checkboxUnchecked,
                ),
            )
        }
    }
}
