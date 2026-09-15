package com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarJunkCategory
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.CalendarCleanerUiState

private const val SCROLLABLE_EVENTS_THRESHOLD = 5

@Composable
internal fun CalendarCategoryCards(
    uiState: CalendarCleanerUiState,
    onExpandClick: (CalendarJunkCategory) -> Unit,
    onSelectAllClick: (CalendarJunkCategory) -> Unit,
    onEventSelectedChange: (eventId: Long, selected: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp),
    ) {
        items(
            items = CalendarJunkCategory.entries,
            key = { "calendar_category_${it.name}" },
            contentType = { "calendar_category" },
        ) { category ->
            CalendarCategoryCard(
                category = category,
                uiState = uiState,
                onExpandClick = { onExpandClick(category) },
                onSelectAllClick = { onSelectAllClick(category) },
                onEventSelectedChange = onEventSelectedChange,
            )
        }
    }
}

@Composable
private fun CalendarCategoryCard(
    category: CalendarJunkCategory,
    uiState: CalendarCleanerUiState,
    onExpandClick: () -> Unit,
    onSelectAllClick: () -> Unit,
    onEventSelectedChange: (eventId: Long, selected: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val events = uiState.junk.events(category)
    val isExpanded = uiState.isExpanded(category)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(13.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            CalendarCategoryHeaderRow(
                category = category,
                count = events.size,
                isExpanded = isExpanded,
                isAllSelected = uiState.isCategoryFullySelected(category),
                onExpandClick = onExpandClick,
                onSelectAllClick = onSelectAllClick,
            )

            if (isExpanded) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    userScrollEnabled = events.size > SCROLLABLE_EVENTS_THRESHOLD,
                ) {
                    items(events, key = { it.id }) { event ->
                        CalendarEventRow(
                            event = event,
                            isSelected = event.id in uiState.selectedIds,
                            onSelectedChange = { selected -> onEventSelectedChange(event.id, selected) },
                        )
                    }
                }
            }
        }
    }
}
