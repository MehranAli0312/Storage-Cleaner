package com.example.alldoccompose.ui.common

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.alldoccompose.R
import com.example.alldoccompose.domain.models.MediaFile
import com.example.alldoccompose.ui.theme.AppTheme
import com.example.alldoccompose.util.formatStorageSize
import java.io.File

@Composable
fun MediaGrid(
    modifier: Modifier = Modifier,
    cell : Int =3,
    items: List<MediaFile>,
    isVideo: Boolean,
    selectedPaths: Set<String>,
    onToggle: (String) -> Unit,
    onPlay: (String) -> Unit = {},
    showCheckbox: Boolean = true,
    onItemClick: ((String) -> Unit)? = null,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(cell),
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        items(items = items, key = { it.path }) { file ->
            MediaGridItem(
                file = file,
                isVideo = isVideo,
                isSelected = file.path in selectedPaths,
                showCheckbox = showCheckbox,
                onToggle = { onToggle(file.path) },
                onPlay = { onPlay(file.path) },
                onItemClick = onItemClick?.let { click -> { click(file.path) } },
            )
        }
    }
}

@Composable
private fun MediaGridItem(
    file: MediaFile,
    isVideo: Boolean,
    isSelected: Boolean,
    showCheckbox: Boolean,
    onToggle: () -> Unit,
    onPlay: () -> Unit,
    onItemClick: (() -> Unit)?,
) {
    val thumbShape = RoundedCornerShape(8.dp)
    val onThumbnailClick = onItemClick ?: onToggle
    Column(modifier = Modifier.clickable(onClick = onThumbnailClick)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(thumbShape)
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
            if (isVideo) {
                Image(
                    painter = painterResource(R.drawable.ic_video_play),
                    contentDescription = null,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .bounceClick {
                            if (onItemClick != null) onItemClick()
                            else onPlay()
                        },
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 4.dp, end = 4.dp, top = 8.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = file.sizeInBytes.formatStorageSize(),
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = if (showCheckbox) Modifier.weight(1f) else Modifier.fillMaxWidth(),
            )
            if (showCheckbox) {
                Checkbox(
                    checked = isSelected,
                    onCheckedChange = { onToggle() },
                    modifier = Modifier.size(20.dp),
                    checkmarkStroke = Stroke(5f),
                    outlineStroke = Stroke(5f),
                    colors = CheckboxDefaults.colors(
                        checkmarkColor = Color.White,
                        checkedColor = MaterialTheme.colorScheme.primary,
                        uncheckedColor = AppTheme.extendedColors.checkboxUnchecked,
                    ),
                )
            }
        }
    }
}