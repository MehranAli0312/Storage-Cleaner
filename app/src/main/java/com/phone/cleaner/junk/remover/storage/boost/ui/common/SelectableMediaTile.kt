package com.phone.cleaner.junk.remover.storage.boost.ui.common

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize

private val TileShape = RoundedCornerShape(14.dp)
private val BadgeShape = RoundedCornerShape(9.dp)
private val BadgeScrim = Color.Black.copy(alpha = 0.5f)
private val DotScrim = Color.Black.copy(alpha = 0.18f)
private val SelectedScrim = Color.Black.copy(alpha = 0.12f)

@Composable
fun SelectableMediaTile(
    model: Any?,
    name: String,
    sizeInBytes: Long,
    isVideo: Boolean,
    durationLabel: String?,
    isSelected: Boolean,
    onToggle: () -> Unit,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(TileShape)
            .background(AppTheme.extendedColors.mediaPlaceholder)
            .combinedClickable(
                onClick = onOpen,
                onLongClick = onToggle,
            ),
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(model)
                .crossfade(true)
                .build(),
            contentDescription = name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            error = painterResource(if (isVideo) R.drawable.place_video else R.drawable.place_image),
        )
        if (isSelected) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SelectedScrim)
                    .border(2.5.dp, colorScheme.primary, TileShape),
            )
        }
        if (isVideo) {
            Image(
                painter = painterResource(R.drawable.ic_video_play),
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(30.dp),
            )
        }
        MediaSelectionDot(
            checked = isSelected,
            onClick = onToggle,
            modifier = Modifier.align(Alignment.TopEnd),
        )
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MediaTileBadge(text = sizeInBytes.formatStorageSize())
            Spacer(modifier = Modifier.weight(1f))
            if (isVideo) durationLabel?.let { MediaTileBadge(text = it) }
        }
    }
}

@Composable
private fun MediaTileBadge(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
        ),
        maxLines = 1,
        modifier = Modifier
            .clip(BadgeShape)
            .background(BadgeScrim)
            .padding(horizontal = 6.dp, vertical = 2.dp),
    )
}

@Composable
private fun MediaSelectionDot(
    checked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(36.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(if (checked) MaterialTheme.colorScheme.primary else DotScrim)
                .border(2.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (checked) {
                Icon(
                    painter = painterResource(R.drawable.ic_check_mark),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(11.dp),
                )
            }
        }
    }
}
