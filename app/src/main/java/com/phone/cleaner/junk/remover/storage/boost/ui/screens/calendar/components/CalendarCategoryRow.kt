package com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarJunkCategory
import com.phone.cleaner.junk.remover.storage.boost.ui.common.Icon3D
import com.phone.cleaner.junk.remover.storage.boost.ui.common.ShimmerBlock
import com.phone.cleaner.junk.remover.storage.boost.ui.common.TileArrowBadge
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.common.rememberAppShimmer
import com.phone.cleaner.junk.remover.storage.boost.ui.common.tileCardSurface
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.models.CalendarRowStatus
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.models.descriptionRes
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.models.glyphRes
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.models.palette
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.models.titleRes
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.components.pressTilt
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.valentinilk.shimmer.shimmer
import java.text.NumberFormat

private val RowShape = RoundedCornerShape(22.dp)
private val ChipShape = RoundedCornerShape(10.dp)
private const val CHIP_ALPHA = 0.1f
private const val BADGE_ALPHA = 0.14f

@Composable
internal fun CalendarCategoryRow(
    category: CalendarJunkCategory,
    status: CalendarRowStatus,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = category.palette.end
    val isClickable = status is CalendarRowStatus.Found
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (isClickable) Modifier.pressTilt() else Modifier)
            .tileCardSurface(RowShape)
            .bounceClick(enabled = isClickable, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon3D(iconRes = category.glyphRes, palette = category.palette, size = 44.dp)
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(category.titleRes),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = when (status) {
                    CalendarRowStatus.Scanning -> stringResource(R.string.calendar_row_scanning)
                    CalendarRowStatus.Clean -> stringResource(R.string.calendar_row_clean)
                    else -> stringResource(category.descriptionRes)
                },
                modifier = Modifier.padding(top = 2.dp),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            RowChip(status = status, accent = accent)
        }
        Spacer(modifier = Modifier.width(8.dp))
        AnimatedContent(
            targetState = status,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            contentKey = { it::class },
            label = "calendarRowTrailing",
        ) { target ->
            RowTrailing(status = target, accent = accent)
        }
    }
}

@Composable
private fun RowChip(status: CalendarRowStatus, accent: Color) {
    val label = when (status) {
        is CalendarRowStatus.Found -> status.hint
        is CalendarRowStatus.Locked -> status.hint
        CalendarRowStatus.Clean -> stringResource(R.string.calendar_row_clean_chip)
        CalendarRowStatus.Scanning -> null
    }
    if (label == null) {
        ShimmerBlock(
            modifier = Modifier
                .padding(top = 8.dp)
                .size(width = 120.dp, height = 12.dp)
                .shimmer(rememberAppShimmer()),
            corner = 6.dp,
        )
        return
    }
    Text(
        text = label,
        modifier = Modifier
            .padding(top = 8.dp)
            .clip(ChipShape)
            .background(accent.copy(alpha = CHIP_ALPHA))
            .padding(horizontal = 9.dp, vertical = 3.dp),
        style = MaterialTheme.typography.labelSmall.copy(
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = accent,
        ),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun RowTrailing(status: CalendarRowStatus, accent: Color) {
    when (status) {
        is CalendarRowStatus.Found -> Row(verticalAlignment = Alignment.CenterVertically) {
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = NumberFormat.getIntegerInstance().format(status.count),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = accent,
                    ),
                    maxLines = 1,
                )
                Text(
                    text = pluralStringResource(R.plurals.calendar_events_unit, status.count),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                    maxLines = 1,
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            TileArrowBadge(tint = accent)
        }

        CalendarRowStatus.Scanning -> CircularProgressIndicator(
            color = accent,
            trackColor = accent.copy(alpha = BADGE_ALPHA),
            strokeWidth = 3.dp,
            modifier = Modifier.size(24.dp),
        )

        CalendarRowStatus.Clean -> StatusBadge(
            iconRes = R.drawable.ic_check_mark,
            tint = AppTheme.extendedColors.accentGreen,
        )

        is CalendarRowStatus.Locked -> StatusBadge(
            iconRes = R.drawable.ic_hero_glyph_lock,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun StatusBadge(iconRes: Int, tint: Color) {
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(tint.copy(alpha = BADGE_ALPHA)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(15.dp),
        )
    }
}
