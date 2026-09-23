package com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarEvent
import com.phone.cleaner.junk.remover.storage.boost.ui.common.SelectionMark
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceCombinedClick
import com.phone.cleaner.junk.remover.storage.boost.ui.common.ListCardPosition
import com.phone.cleaner.junk.remover.storage.boost.ui.common.cardShape
import com.phone.cleaner.junk.remover.storage.boost.ui.common.hasBottomEdge
import com.phone.cleaner.junk.remover.storage.boost.ui.common.hasTopEdge
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme

private val InnerRowShape = RoundedCornerShape(16.dp)
private val ChipShape = RoundedCornerShape(9.dp)
private const val CHIP_ALPHA = 0.1f
private const val SELECTED_ROW_ALPHA = 0.6f

@Composable
internal fun CalendarEventRow(
    event: CalendarEvent,
    accent: Color,
    isSelected: Boolean,
    position: ListCardPosition,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val rowBackground by animateColorAsState(
        targetValue = if (isSelected) {
            AppTheme.extendedColors.softAccent.copy(alpha = SELECTED_ROW_ALPHA)
        } else {
            Color.Transparent
        },
        label = "calendarRowBackground",
    )
    val chipLabel = rememberRecurrenceChipLabel(event.recurrence)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(position.cardShape())
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(
                start = 6.dp,
                end = 6.dp,
                top = if (position.hasTopEdge) 6.dp else 0.dp,
                bottom = if (position.hasBottomEdge) 6.dp else 0.dp,
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(InnerRowShape)
                .background(rowBackground)
                .bounceCombinedClick(onClick = onClick, onLongClick = onLongClick)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CalendarDateTile(timeMs = event.startMs, bandColor = accent)
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = event.title.ifBlank { stringResource(R.string.calendar_event_untitled) },
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (event.title.isBlank()) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onBackground
                        },
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = rememberEventMetaLabel(event),
                    modifier = Modifier.padding(top = 3.dp),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (chipLabel != null) {
                    RecurrenceChip(label = chipLabel, accent = accent)
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            SelectionMark(isSelected = isSelected)
        }
    }
}

@Composable
private fun RecurrenceChip(label: String, accent: Color) {
    Row(
        modifier = Modifier
            .padding(top = 6.dp)
            .clip(ChipShape)
            .background(accent.copy(alpha = CHIP_ALPHA))
            .padding(horizontal = 8.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_calendar_glyph_repeat),
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(10.dp),
        )
        Text(
            text = label,
            modifier = Modifier.padding(start = 4.dp),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = accent,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
