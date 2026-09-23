package com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridItemSpanScope
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateSet
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.os.ConfigurationCompat
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.WhatsAppMediaEntity
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.SelectAllAction
import com.phone.cleaner.junk.remover.storage.boost.ui.common.SelectionDeleteBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.models.WaDirection
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.models.WaSortOrder
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.models.filterDirection
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.models.listPosition
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.models.monthSections
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.models.sortedFor
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.models.style
import com.phone.cleaner.junk.remover.storage.boost.util.WhatsAppMediaType
import java.util.Locale

private const val GRID_COLUMNS = 3
private val FullSpan: LazyGridItemSpanScope.() -> GridItemSpan = { GridItemSpan(maxLineSpan) }

@Composable
internal fun WaSeeAllLayout(
    type: WhatsAppMediaType,
    items: List<WhatsAppMediaEntity>,
    isLoading: Boolean,
    showDirectionTabs: Boolean,
    selectedPaths: SnapshotStateSet<String>,
    onBack: () -> Unit,
    onOpen: ((WhatsAppMediaEntity) -> Unit)?,
    onDelete: () -> Unit,
) {
    var direction by rememberSaveable { mutableStateOf(WaDirection.RECEIVED) }
    var sortOrder by rememberSaveable { mutableStateOf(WaSortOrder.LARGEST) }
    val isGrid = type == WhatsAppMediaType.IMAGE || type == WhatsAppMediaType.VIDEO
    val locale = ConfigurationCompat.getLocales(LocalConfiguration.current)[0] ?: Locale.getDefault()

    val visibleItems = remember(items, direction, showDirectionTabs) {
        if (showDirectionTabs) items.filterDirection(direction) else items
    }
    val sortedItems = remember(visibleItems, sortOrder) { visibleItems.sortedFor(sortOrder) }
    val sections = remember(visibleItems, sortOrder, locale, isGrid) {
        if (isGrid) visibleItems.monthSections(sortOrder, locale) else emptyList()
    }

    LaunchedEffect(visibleItems) {
        selectedPaths.retainAll(visibleItems.map { it.path }.toHashSet())
    }

    val selectedCount = selectedPaths.size
    val isSelectionMode = selectedCount > 0
    val selectedBytes = visibleItems.filter { it.path in selectedPaths }.sumOf { it.sizeInBytes }
    val allSelected = visibleItems.isNotEmpty() && visibleItems.all { it.path in selectedPaths }

    fun toggle(path: String) {
        if (!selectedPaths.remove(path)) selectedPaths.add(path)
    }

    fun toggleGroup(group: List<WhatsAppMediaEntity>) {
        val paths = group.map { it.path }
        if (paths.all { it in selectedPaths }) selectedPaths.removeAll(paths.toSet()) else selectedPaths.addAll(paths)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        AppBar(
            text = if (isSelectionMode) {
                stringResource(R.string.n_selected, selectedCount)
            } else {
                stringResource(type.style.titleRes)
            },
            navItem = {
                Icon(
                    painter = painterResource(if (isSelectionMode) R.drawable.ic_close else R.drawable.ic_back),
                    contentDescription = stringResource(if (isSelectionMode) R.string.clear_selection else R.string.back),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.bounceClick {
                        if (isSelectionMode) selectedPaths.clear() else onBack()
                    },
                )
            },
            menuItems = if (visibleItems.isNotEmpty()) {
                { SelectAllAction(allSelected = allSelected, onToggle = { toggleGroup(visibleItems) }) }
            } else {
                null
            },
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            if (isLoading) {
                WaSeeAllShimmer(isGrid = isGrid)
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(GRID_COLUMNS),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 120.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(if (isGrid) 8.dp else 0.dp),
                ) {
                    item(key = "wa_summary", span = FullSpan) {
                        WaSeeAllSummaryCard(type = type, items = items)
                    }
                    if (showDirectionTabs) {
                        item(key = "wa_tabs", span = FullSpan) {
                            WaDirectionTabs(
                                selected = direction,
                                receivedBytes = items.filterDirection(WaDirection.RECEIVED).sumOf { it.sizeInBytes },
                                sentBytes = items.filterDirection(WaDirection.SENT).sumOf { it.sizeInBytes },
                                onSelect = { selected ->
                                    if (selected != direction) {
                                        direction = selected
                                        selectedPaths.clear()
                                    }
                                },
                                modifier = Modifier.padding(top = 12.dp),
                            )
                        }
                    }
                    if (visibleItems.isEmpty()) {
                        item(key = "wa_empty", span = FullSpan) {
                            WaSeeAllEmpty(type = type, modifier = Modifier.padding(top = 12.dp))
                        }
                    } else {
                        item(key = "wa_sort", span = FullSpan) {
                            WaSortChips(
                                selected = sortOrder,
                                onSelect = { sortOrder = it },
                                modifier = Modifier.padding(top = 12.dp, bottom = 8.dp),
                            )
                        }
                        if (isGrid) {
                            sections.forEach { section ->
                                item(key = "wa_month_${section.key}", span = FullSpan) {
                                    WaGroupHeader(
                                        label = section.label,
                                        type = type,
                                        items = section.items,
                                        allSelected = section.items.all { it.path in selectedPaths },
                                        onToggle = { toggleGroup(section.items) },
                                    )
                                }
                                items(items = section.items, key = { it.path }) { entity ->
                                    WaMediaTile(
                                        entity = entity,
                                        isSelected = entity.path in selectedPaths,
                                        isSelectionMode = isSelectionMode,
                                        onToggle = { toggle(entity.path) },
                                        onOpen = { onOpen?.invoke(entity) ?: toggle(entity.path) },
                                    )
                                }
                            }
                        } else {
                            fileRows(
                                items = sortedItems,
                                selectedPaths = selectedPaths,
                                isSelectionMode = isSelectionMode,
                                onToggle = ::toggle,
                                onOpen = onOpen,
                            )
                        }
                    }
                }
            }

            SelectionDeleteBar(
                visible = isSelectionMode,
                count = selectedCount,
                freedBytes = selectedBytes,
                onDelete = onDelete,
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}

private fun LazyGridScope.fileRows(
    items: List<WhatsAppMediaEntity>,
    selectedPaths: SnapshotStateSet<String>,
    isSelectionMode: Boolean,
    onToggle: (String) -> Unit,
    onOpen: ((WhatsAppMediaEntity) -> Unit)?,
) {
    itemsIndexed(items = items, key = { _, entity -> entity.path }, span = { _, _ -> GridItemSpan(maxLineSpan) }) { index, entity ->
        WaFileRow(
            entity = entity,
            position = listPosition(index, items.size),
            isSelected = entity.path in selectedPaths,
            isSelectionMode = isSelectionMode,
            onToggle = { onToggle(entity.path) },
            onOpen = onOpen?.let { open -> { open(entity) } },
        )
    }
}

