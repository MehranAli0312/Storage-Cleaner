package com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkCategory
import com.phone.cleaner.junk.remover.storage.boost.ui.common.junk.CleanableListItem
import com.phone.cleaner.junk.remover.storage.boost.ui.common.junk.JunkCategoryHeaderRow
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.settings.components.SettingDivider

private val ExpandedListMaxHeight = 360.dp
private const val ScrollableItemThreshold = 5

@Composable
fun JunkCategoryCard(
    category: JunkCategory,
    isLocked: Boolean,
    onExpandClick: () -> Unit,
    onSelectAllClick: () -> Unit,
    onLockedClick: () -> Unit,
    onItemSelectionChange: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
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
            JunkCategoryHeaderRow(
                category = category,
                onExpandClick = onExpandClick,
                onSelectAllClick = onSelectAllClick,
                isLocked = isLocked,
                showSize = category.type.showsSize && category.totalSizeBytes > 0L,
                onLockedClick = onLockedClick,
            )

            if (!isLocked && category.type.isExpandable && category.isExpanded && category.items.isNotEmpty()) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = ExpandedListMaxHeight),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    userScrollEnabled = category.items.size > ScrollableItemThreshold,
                ) {
                    items(
                        items = category.items,
                        key = { it.id },
                    ) { item ->
                        CleanableListItem(
                            item = item,
                            isSelected = item.id in category.selectedIds,
                            onSelectionChange = { isSelected ->
                                onItemSelectionChange(item.id, isSelected)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            showSize = category.type.showsSize,
                        )
                        SettingDivider()
                    }
                }
            }
        }
    }
}
