package com.phone.cleaner.junk.remover.storage.boost.ui.common

import android.text.format.DateUtils
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.components.WaSortChips
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.models.WaSortOrder
import kotlinx.coroutines.launch
import java.io.File

private const val MILLIS_PER_SECOND = 1000L

@Composable
fun MediaGrid(
    modifier: Modifier = Modifier,
    cell: Int = 3,
    items: List<MediaFile>,
    isVideo: Boolean,
    selectedPaths: Set<String>,
    onToggle: (String) -> Unit,
    onPlay: (String) -> Unit = {},
    onPreview: (String) -> Unit = {},
    showSortChips: Boolean = false,
) {
    var sortOrder by rememberSaveable { mutableStateOf(WaSortOrder.LARGEST) }
    val visibleItems = remember(items, sortOrder, showSortChips) {
        if (showSortChips) items.sortedFor(sortOrder) else items
    }
    val gridState = rememberLazyGridState()
    val scope = rememberCoroutineScope()

    LazyVerticalGrid(
        columns = GridCells.Fixed(cell),
        state = gridState,
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (showSortChips) {
            item(key = "media_sort", span = { GridItemSpan(maxLineSpan) }) {
                WaSortChips(
                    selected = sortOrder,
                    onSelect = { order ->
                        if (order != sortOrder) {
                            sortOrder = order
                            scope.launch { gridState.scrollToItem(0) }
                        }
                    },
                    modifier = Modifier.padding(top = 12.dp, bottom = 8.dp),
                )
            }
        }
        items(items = visibleItems, key = { it.path }) { file ->
            MediaFileTile(
                file = file,
                isVideo = isVideo,
                isSelected = file.path in selectedPaths,
                onToggle = { onToggle(file.path) },
                onOpen = { if (isVideo) onPlay(file.path) else onPreview(file.path) },
            )
        }
    }
}

@Composable
fun MediaFileTile(
    file: MediaFile,
    isVideo: Boolean,
    isSelected: Boolean,
    onToggle: () -> Unit,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SelectableMediaTile(
        model = File(file.path),
        name = file.name,
        sizeInBytes = file.sizeInBytes,
        isVideo = isVideo,
        durationLabel = file.durationLabel,
        isSelected = isSelected,
        onToggle = onToggle,
        onOpen = onOpen,
        modifier = modifier,
    )
}

private val MediaFile.durationLabel: String?
    get() = durationMs.takeIf { it > 0L }?.let { DateUtils.formatElapsedTime(it / MILLIS_PER_SECOND) }
