package com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize

private val HeroShape = RoundedCornerShape(24.dp)
private val ChipShape = RoundedCornerShape(10.dp)
private val HeroVerticalPadding = 18.dp
private val TrailingWidth = 118.dp
private const val SECONDARY_TEXT_ALPHA = 0.85f
private const val CHIP_ALPHA = 0.18f
internal const val HERO_TRACK_ALPHA = 0.22f
private const val BUBBLE_ALPHA = 0.08f

@Composable
internal fun DuplicateHeroSurface(
    gradient: List<Color>,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Box(
        modifier = modifier
            .fillMaxWidth()
            .pressTilt()
            .shadow(
                elevation = 10.dp,
                shape = HeroShape,
                ambientColor = AppTheme.extendedColors.contactShadow,
                spotColor = AppTheme.extendedColors.contactShadow,
            )
            .clip(HeroShape)
            .background(Brush.linearGradient(gradient)),
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val endX = if (isRtl) 0f else size.width
            drawCircle(
                color = Color.White.copy(alpha = BUBBLE_ALPHA),
                radius = 52.dp.toPx(),
                center = Offset(if (isRtl) endX + 26.dp.toPx() else endX - 26.dp.toPx(), 12.dp.toPx()),
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .padding(start = 18.dp, end = 10.dp, top = HeroVerticalPadding, bottom = HeroVerticalPadding),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}

@Composable
internal fun DuplicateHeroCard(
    gradient: List<Color>,
    reclaimableBytes: Long,
    totalBytes: Long,
    selectedBytes: Long,
    summary: String,
    modifier: Modifier = Modifier,
    trailing: @Composable BoxScope.() -> Unit,
) {
    DuplicateHeroSurface(gradient = gradient, modifier = modifier) {
        AnimatedContent(
            targetState = selectedBytes > 0L,
            modifier = Modifier.weight(1f),
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "heroMode",
        ) { hasSelection ->
            if (hasSelection) {
                HeroSelectedSummary(selectedBytes = selectedBytes, totalBytes = totalBytes)
            } else {
                HeroIdleSummary(reclaimableBytes = reclaimableBytes, summary = summary)
            }
        }
        Box(
            modifier = Modifier
                .width(TrailingWidth)
                .fillMaxHeight(),
            contentAlignment = Alignment.Center,
            content = trailing,
        )
    }
}

@Composable
private fun HeroIdleSummary(reclaimableBytes: Long, summary: String) {
    Column {
        HeroCaption(text = stringResource(R.string.media_group_space_can_free))
        HeroAmount(text = reclaimableBytes.formatStorageSize())
        Text(
            text = summary,
            style = heroSecondaryStyle(),
            maxLines = 1,
            modifier = Modifier.basicMarquee(),
        )
        Text(
            text = stringResource(R.string.media_group_best_kept_safe),
            modifier = Modifier
                .padding(top = 8.dp)
                .clip(ChipShape)
                .background(Color.White.copy(alpha = CHIP_ALPHA))
                .padding(horizontal = 10.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            ),
            maxLines = 1,
        )
    }
}

@Composable
private fun HeroSelectedSummary(selectedBytes: Long, totalBytes: Long) {
    val progress by animateFloatAsState(
        targetValue = if (totalBytes > 0L) (selectedBytes.toFloat() / totalBytes).coerceIn(0f, 1f) else 0f,
        label = "heroProgress",
    )
    Column {
        HeroCaption(text = stringResource(R.string.media_group_ready_to_free))
        HeroAmount(text = selectedBytes.formatStorageSize())
        Text(
            text = stringResource(R.string.media_group_of_total, totalBytes.formatStorageSize()),
            style = heroSecondaryStyle(),
            maxLines = 1,
        )
        HeroProgressTrack(
            progress = progress,
            modifier = Modifier
                .padding(top = 10.dp)
                .width(150.dp)
                .height(6.dp),
        )
    }
}

@Composable
internal fun HeroProgressTrack(progress: Float, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(ChipShape)
            .background(Color.White.copy(alpha = HERO_TRACK_ALPHA)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(progress)
                .clip(ChipShape)
                .background(Color.White),
        )
    }
}

@Composable
internal fun HeroCaption(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium.copy(
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White.copy(alpha = SECONDARY_TEXT_ALPHA),
        ),
        maxLines = 1,
    )
}

@Composable
internal fun HeroAmount(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.headlineLarge.copy(
            fontSize = 34.sp,
            fontWeight = FontWeight.Black,
            color = Color.White,
        ),
        maxLines = 1,
    )
}

@Composable
internal fun heroSecondaryStyle(): TextStyle = MaterialTheme.typography.labelMedium.copy(
    fontSize = 12.5.sp,
    fontWeight = FontWeight.Medium,
    color = Color.White.copy(alpha = SECONDARY_TEXT_ALPHA),
)
