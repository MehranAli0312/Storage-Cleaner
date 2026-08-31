package com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarEvent
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarEventGroup
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppCheckbox
import com.phone.cleaner.junk.remover.storage.boost.ui.common.SelectAllChip

/** The scrolling stack of month cards. */
@Composable
internal fun CalendarEventGroupList(
    groups: List<CalendarEventGroup>,
    selectedIds: Set<Long>,
    isGroupSelected: (CalendarEventGroup) -> Boolean,
    onGroupSelectAll: (monthStartMs: Long) -> Unit,
    onEventSelectedChange: (eventId: Long, selected: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(groups, key = { it.monthStartMs }) { group ->
            CalendarMonthCard(
                group = group,
                selectedIds = selectedIds,
                allSelected = isGroupSelected(group),
                onGroupSelectAll = { onGroupSelectAll(group.monthStartMs) },
                onEventSelectedChange = onEventSelectedChange,
            )
        }
    }
}

/** One month of events: the month name with its own Select All, then the event rows. */
@Composable
private fun CalendarMonthCard(
    group: CalendarEventGroup,
    selectedIds: Set<Long>,
    allSelected: Boolean,
    onGroupSelectAll: () -> Unit,
    onEventSelectedChange: (eventId: Long, selected: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = rememberMonthLabel(group.monthStartMs),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
                modifier = Modifier.weight(1f),
            )
            SelectAllChip(
                onClick = onGroupSelectAll,
                allSelected = allSelected,
            )
        }

        group.events.forEachIndexed { index, event ->
            CalendarEventRow(
                event = event,
                isSelected = event.id in selectedIds,
                onSelectedChange = { selected -> onEventSelectedChange(event.id, selected) },
                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            )
            if (index < group.events.lastIndex) {
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                    thickness = 0.5.dp,
                )
            }
        }
    }
}

/**
 * One event: tick, then title over its start time and the calendar it belongs to, with a
 * repeat chip on the right for events that recur.
 */
@Composable
private fun CalendarEventRow(
    event: CalendarEvent,
    isSelected: Boolean,
    onSelectedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val recurrenceLabel = rememberRecurrenceLabel(event.recurrence)

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AppCheckbox(
            checked = isSelected,
            onCheckedChange = { onSelectedChange(!isSelected) },
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = event.title.ifBlank { stringResource(R.string.calendar_event_untitled) },
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = rememberEventDateLabel(event.startMs, event.isAllDay),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (event.accountName.isNotBlank()) {
                Text(
                    text = event.accountName,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        if (recurrenceLabel != null) {
            RecurrenceChip(label = recurrenceLabel)
        }
    }
}

@Composable
private fun RecurrenceChip(
    label: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(49.dp))
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.05f))
            .defaultMinSize(minWidth = 100.dp, minHeight = 17.dp)
            .padding(horizontal = 8.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 9.sp,
                color = MaterialTheme.colorScheme.onBackground,
            ),
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
