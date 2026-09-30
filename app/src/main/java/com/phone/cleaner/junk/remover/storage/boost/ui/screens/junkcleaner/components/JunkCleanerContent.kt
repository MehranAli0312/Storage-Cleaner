package com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CleanableItem
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkCategory
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkCategoryGroup
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkCategoryType
import com.phone.cleaner.junk.remover.storage.boost.ui.common.InfoTipCard
import com.phone.cleaner.junk.remover.storage.boost.ui.common.listCardPosition
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.models.JunkListEntry
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.models.entriesFor
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.models.isLocked
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.models.isProLocked
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.models.selectionState
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.JunkCleanerUiState

@Composable
internal fun JunkCleanerContent(
    uiState: JunkCleanerUiState,
    isPro: Boolean,
    onExpandClick: (JunkCategoryType) -> Unit,
    onSelectAllClick: (JunkCategoryType) -> Unit,
    onGroupToggle: (JunkCategoryGroup) -> Unit,
    onLockedClick: (JunkCategoryType) -> Unit,
    onProLockedClick: () -> Unit,
    onItemClick: (JunkCategory, CleanableItem) -> Unit,
    onItemLongClick: (JunkCategory, CleanableItem) -> Unit,
    onEnableAutoClean: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hasFoundJunk = uiState.categories.any { it.items.isNotEmpty() }
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
    ) {
        item(key = "junk_hero", contentType = "hero") {
            JunkCleanerHero(uiState = uiState, modifier = Modifier.padding(bottom = 8.dp))
        }
        if (uiState.isScanning) {
            item(key = "junk_stages_title", contentType = "title") {
                SectionTitle(text = stringResource(R.string.junk_section_what_we_check))
            }
            item(key = "junk_stages", contentType = "stages") {
                JunkScanStagesCard(uiState = uiState, modifier = Modifier.padding(bottom = 8.dp))
            }
        }
        uiState.sections.forEach { section ->
            val group = section.group
            val unlocked = section.categories.filterNot {
                uiState.isLocked(it.type) || it.type.isProLocked(isPro)
            }
            val canToggleGroup = !uiState.isScanning && unlocked.any { it.items.isNotEmpty() }
            item(key = "junk_group_${group.name}", contentType = "group_header") {
                JunkGroupHeader(
                    group = group,
                    sizeBytes = uiState.groupSizeBytes(group),
                    selection = if (canToggleGroup) unlocked.selectionState() else null,
                    onToggle = { onGroupToggle(group) },
                )
            }
            if (group == JunkCategoryGroup.AUTO_CLEAN && !uiState.hasAutomationAccess) {
                item(key = "junk_auto_clean", contentType = "auto_clean") {
                    JunkAutoCleanCard(onEnableClick = onEnableAutoClean)
                }
            } else {
                val entries = uiState.entriesFor(section.categories, isPro)
                itemsIndexed(
                    items = entries,
                    key = { _, entry -> entry.key },
                    contentType = { _, entry -> entry::class },
                ) { index, entry ->
                    val position = listCardPosition(index, entries.size)
                    when {
                        entry is JunkListEntry.Category && entry.category.type.isProLocked(isPro) -> JunkProLockedRow(
                            category = entry.category,
                            position = position,
                            onUnlockClick = onProLockedClick,
                        )

                        entry is JunkListEntry.Category -> JunkCategoryRow(
                            category = entry.category,
                            position = position,
                            isLocked = uiState.isLocked(entry.category.type),
                            isScanning = uiState.isScanning && !uiState.isStageScanned(entry.category.type.scanStage),
                            onExpandClick = { onExpandClick(entry.category.type) },
                            onSelectAllClick = { onSelectAllClick(entry.category.type) },
                            onLockedClick = { onLockedClick(entry.category.type) },
                        )

                        entry is JunkListEntry.Item -> JunkItemRow(
                            item = entry.item,
                            type = entry.category.type,
                            isSelected = entry.item.id in entry.category.selectedIds,
                            position = position,
                            onClick = { onItemClick(entry.category, entry.item) },
                            onLongClick = { onItemLongClick(entry.category, entry.item) },
                        )
                    }
                }
            }
        }
        if (!uiState.isScanning && hasFoundJunk) {
            item(key = "junk_tip", contentType = "tip") {
                InfoTipCard(
                    iconRes = R.drawable.ic_hero_sparkle,
                    title = stringResource(R.string.junk_tip_title),
                    body = stringResource(R.string.junk_tip_body),
                    modifier = Modifier.padding(top = 20.dp),
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(top = 12.dp, bottom = 10.dp),
        style = MaterialTheme.typography.titleMedium.copy(
            fontSize = 16.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground,
        ),
    )
}
