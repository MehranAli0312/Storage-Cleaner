package com.phone.cleaner.junk.remover.storage.boost.ui.screens.filecleaner.components

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.os.ConfigurationCompat
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AllDocumentEntity
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.Icon3D
import com.phone.cleaner.junk.remover.storage.boost.ui.common.SelectAllAction
import com.phone.cleaner.junk.remover.storage.boost.ui.common.SelectionDeleteBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.common.tileCardSurface
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.filecleaner.models.FileManagerSection
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.filecleaner.models.inSection
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.filecleaner.models.oldFileCutoffSeconds
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.filecleaner.models.olderThan
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.filecleaner.models.sortedFor
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.filecleaner.models.style
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.components.SortChip
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.components.WaSeeAllShimmer
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.models.WaSortOrder
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.models.listPosition
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val SummaryShape = RoundedCornerShape(24.dp)
private const val MILLIS_PER_SECOND = 1000L
private const val MONTH_YEAR_SKELETON = "MMMyyyy"
private const val OLD_FILTER_KEY = "fm_old_filter"

@Composable
internal fun FileManagerListLayout(
    section: FileManagerSection,
    documents: List<AllDocumentEntity>,
    isLoading: Boolean,
    selectedPaths: SnapshotStateSet<String>,
    onBack: () -> Unit,
    onDelete: () -> Unit,
) {
    var sortOrder by rememberSaveable { mutableStateOf(WaSortOrder.LARGEST) }
    var onlyOldFiles by rememberSaveable { mutableStateOf(false) }
    val cutoffSeconds = remember { oldFileCutoffSeconds() }
    val listState = rememberLazyListState()

    val sectionItems = remember(documents, section, cutoffSeconds) {
        documents.inSection(section, cutoffSeconds)
    }
    val visibleItems = remember(sectionItems, onlyOldFiles, sortOrder, cutoffSeconds) {
        val filtered = if (onlyOldFiles) sectionItems.olderThan(cutoffSeconds) else sectionItems
        filtered.sortedFor(sortOrder)
    }

    LaunchedEffect(visibleItems) {
        selectedPaths.retainAll(visibleItems.map { it.path }.toHashSet())
    }
    LaunchedEffect(sortOrder, onlyOldFiles) {
        listState.scrollToItem(0)
    }

    val selectedCount = selectedPaths.size
    val isSelectionMode = selectedCount > 0
    val selectedBytes = visibleItems.filter { it.path in selectedPaths }.sumOf { it.sizeInBytes }
    val allSelected = visibleItems.isNotEmpty() && visibleItems.all { it.path in selectedPaths }

    fun toggle(path: String) {
        if (!selectedPaths.remove(path)) selectedPaths.add(path)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        AppBar(
            text = if (isSelectionMode) {
                stringResource(R.string.n_selected, selectedCount)
            } else {
                stringResource(section.style.titleRes)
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
                {
                    SelectAllAction(
                        allSelected = allSelected,
                        onToggle = {
                            val paths = visibleItems.map { it.path }
                            if (allSelected) selectedPaths.removeAll(paths.toSet()) else selectedPaths.addAll(paths)
                        },
                    )
                }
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
                WaSeeAllShimmer(isGrid = false)
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 120.dp),
                ) {
                    item(key = "fm_summary") {
                        FileSectionSummaryCard(section = section, items = sectionItems)
                    }
                    item(key = "fm_chips") {
                        FileListChips(
                            sortOrder = sortOrder,
                            onSortSelected = { sortOrder = it },
                            showOldFilter = section != FileManagerSection.OLD,
                            onlyOldFiles = onlyOldFiles,
                            onOldFilterToggle = { onlyOldFiles = !onlyOldFiles },
                            modifier = Modifier.padding(top = 12.dp, bottom = 8.dp),
                        )
                    }
                    if (visibleItems.isEmpty()) {
                        item(key = "fm_empty") {
                            FileCleanerEmptyHint()
                        }
                    } else {
                        itemsIndexed(items = visibleItems, key = { _, doc -> doc.path }) { index, doc ->
                            FileSelectableRow(
                                doc = doc,
                                position = listPosition(index, visibleItems.size),
                                isSelected = doc.path in selectedPaths,
                                onToggle = { toggle(doc.path) },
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

@Composable
private fun FileSectionSummaryCard(
    section: FileManagerSection,
    items: List<AllDocumentEntity>,
) {
    val style = section.style
    val colorScheme = MaterialTheme.colorScheme
    val locale = ConfigurationCompat.getLocales(LocalConfiguration.current)[0] ?: Locale.getDefault()
    val oldestSeconds = items.filter { it.dateModifiedRaw > 0L }.minOfOrNull { it.dateModifiedRaw }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .tileCardSurface(SummaryShape)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon3D(iconRes = style.glyphRes, palette = style.palette, size = 46.dp)
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = pluralStringResource(
                    R.plurals.wa_file_count,
                    items.size,
                    NumberFormat.getIntegerInstance().format(items.size),
                ),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = colorScheme.onBackground,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (oldestSeconds != null) {
                Text(
                    text = stringResource(R.string.fm_oldest_from, monthYearLabel(oldestSeconds, locale)),
                    modifier = Modifier.padding(top = 3.dp),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = colorScheme.onSurfaceVariant,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = items.sumOf { it.sizeInBytes }.formatStorageSize(),
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                color = colorScheme.onBackground,
            ),
            maxLines = 1,
        )
    }
}

@Composable
private fun FileListChips(
    sortOrder: WaSortOrder,
    onSortSelected: (WaSortOrder) -> Unit,
    showOldFilter: Boolean,
    onlyOldFiles: Boolean,
    onOldFilterToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(WaSortOrder.entries, key = { it.name }) { order ->
            SortChip(
                label = stringResource(order.labelRes),
                isSelected = order == sortOrder,
                onClick = { onSortSelected(order) },
            )
        }
        if (showOldFilter) {
            item(key = OLD_FILTER_KEY) {
                SortChip(
                    label = stringResource(R.string.fm_old_files),
                    isSelected = onlyOldFiles,
                    onClick = onOldFilterToggle,
                )
            }
        }
    }
}

private fun monthYearLabel(epochSeconds: Long, locale: Locale): String =
    SimpleDateFormat(DateFormat.getBestDateTimePattern(locale, MONTH_YEAR_SKELETON), locale)
        .format(Date(epochSeconds * MILLIS_PER_SECOND))
