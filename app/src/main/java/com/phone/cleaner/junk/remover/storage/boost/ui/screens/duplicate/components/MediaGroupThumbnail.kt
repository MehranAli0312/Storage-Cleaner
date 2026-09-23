package com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceCombinedClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models.MediaGroupKind
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models.durationLabel
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize

private val ThumbShape = RoundedCornerShape(14.dp)
private val PhotoThumbWidth = 56.dp
private val VideoThumbWidth = 84.dp
private val ThumbHeight = 56.dp
private val RingWidth = 2.5.dp
private const val SELECTED_TINT_ALPHA = 0.18f
private const val IDLE_MARK_ALPHA = 0.18f
private const val SCRIM_ALPHA = 0.55f
private const val VIDEO_GLYPH_ALPHA = 0.9f

@Composable
internal fun MediaGroupThumbnail(
    file: MediaFile,
    kind: MediaGroupKind,
    isBest: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val primary = MaterialTheme.colorScheme.primary
    val green = AppTheme.extendedColors.accentGreen
    val ringColor by animateColorAsState(
        targetValue = when {
            isSelected -> primary
            isBest -> green
            else -> Color.Transparent
        },
        label = "thumbRing",
    )
    val glow by animateDpAsState(if (isSelected) 8.dp else 0.dp, label = "thumbGlow")
    val width = if (kind == MediaGroupKind.VIDEO) VideoThumbWidth else PhotoThumbWidth

    Box(
        modifier = modifier
            .size(width = width, height = ThumbHeight)
            .bounceCombinedClick(onClick = onClick, onLongClick = onLongClick)
            .shadow(elevation = glow, shape = ThumbShape, ambientColor = primary, spotColor = primary)
            .clip(ThumbShape),
    ) {
        MediaThumbnailImage(file = file, modifier = Modifier.fillMaxSize())
        ThumbnailFooter(file = file, kind = kind)
        if (kind == MediaGroupKind.VIDEO) {
            Icon(
                painter = painterResource(R.drawable.ic_play_triangle),
                contentDescription = null,
                tint = Color.White.copy(alpha = VIDEO_GLYPH_ALPHA),
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(width = 10.dp, height = 12.dp),
            )
        }
        if (isSelected) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(primary.copy(alpha = SELECTED_TINT_ALPHA)),
            )
        }
        Box(
            modifier = Modifier
                .matchParentSize()
                .border(RingWidth, ringColor, ThumbShape),
        )
        ThumbnailMark(isBest = isBest, isSelected = isSelected)
    }
}

@Composable
private fun BoxScope.ThumbnailFooter(file: MediaFile, kind: MediaGroupKind) {
    val label = remember(file.path, kind) {
        if (kind == MediaGroupKind.VIDEO) file.durationLabel ?: file.sizeInBytes.formatStorageSize()
        else file.sizeInBytes.formatStorageSize()
    }
    Box(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .fillMaxWidth()
            .height(22.dp)
            .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = SCRIM_ALPHA)))),
    )
    Text(
        text = label,
        modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(start = 5.dp, bottom = 3.dp),
        style = MaterialTheme.typography.labelSmall.copy(
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
        ),
        maxLines = 1,
    )
}

@Composable
private fun BoxScope.ThumbnailMark(isBest: Boolean, isSelected: Boolean) {
    val markModifier = Modifier
        .align(Alignment.TopEnd)
        .padding(top = 4.dp, end = 4.dp)
        .size(16.dp)
        .clip(CircleShape)
    when {
        isSelected -> Box(
            modifier = markModifier.background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_check_mark),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(12.dp),
            )
        }

        isBest -> Box(
            modifier = markModifier.background(AppTheme.extendedColors.accentGreen),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_rate_star),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(10.dp),
            )
        }

        else -> Box(
            modifier = markModifier
                .background(Color.Black.copy(alpha = IDLE_MARK_ALPHA))
                .border(1.5.dp, Color.White, CircleShape),
        )
    }
}
