package com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DIndigoEnd
import java.io.File

private const val PLAY_BADGE_ALPHA = 0.92f
private const val PLAY_GLYPH_RATIO = 0.42f

@Composable
internal fun MediaThumbnailImage(
    file: MediaFile,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.background(AppTheme.extendedColors.mediaPlaceholder)) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(File(file.path))
                .crossfade(true)
                .build(),
            contentDescription = file.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
internal fun MediaPlayBadge(
    size: Dp,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = PLAY_BADGE_ALPHA)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_play_triangle),
            contentDescription = null,
            tint = Icon3DIndigoEnd,
            modifier = Modifier
                .absolutePadding(left = 2.dp)
                .size(size * PLAY_GLYPH_RATIO),
        )
    }
}
