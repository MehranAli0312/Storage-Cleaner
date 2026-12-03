package com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models.DuplicateCopyGroupItem

@Composable
internal fun DuplicateCopyContent(
    groups: List<DuplicateCopyGroupItem>,
    selectedPaths: Set<String>,
    keepBestShots: Boolean,
    onKeepBestShotsChange: (Boolean) -> Unit,
    onToggle: (String) -> Unit,
    onSetSelection: (Collection<String>, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "smart_select") {
            MediaSmartSelectCard(checked = keepBestShots, onCheckedChange = onKeepBestShotsChange)
        }
        item(key = "section_header") {
            GroupSectionHeader(groupCount = groups.size)
        }
        items(items = groups, key = { it.key }) { group ->
            DuplicateCopyGroupCard(
                item = group,
                selectedPaths = selectedPaths,
                onToggle = onToggle,
                onSetSelection = onSetSelection,
                modifier = Modifier.animateItem(),
            )
        }
    }
}
