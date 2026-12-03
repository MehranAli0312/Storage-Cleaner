package com.phone.cleaner.junk.remover.storage.boost.ui.screens.video.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile
import com.phone.cleaner.junk.remover.storage.boost.ui.common.MediaFileTile
import com.phone.cleaner.junk.remover.storage.boost.ui.common.sortedFor
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.components.WaSortChips
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.models.WaSortOrder
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import kotlinx.coroutines.launch

private const val VIDEO_COLUMNS = 3

@Composable
internal fun AllVideosList(
    modifier: Modifier = Modifier,
    videos: List<MediaFile>,
    selectedPaths: Set<String>,
    onToggle: (String) -> Unit,
    onPlay: (String) -> Unit,
) {
    var sortOrder by rememberSaveable { mutableStateOf(WaSortOrder.LARGEST) }
    val totalSize = remember(videos) { videos.sumOf { it.sizeInBytes } }
    val rows = remember(videos, sortOrder) { videos.sortedFor(sortOrder).chunked(VIDEO_COLUMNS) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        state = listState,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    ) {
        item(key = "sort") {
            WaSortChips(
                selected = sortOrder,
                onSelect = { order ->
                    if (order != sortOrder) {
                        sortOrder = order
                        scope.launch { listState.scrollToItem(0) }
                    }
                },
                modifier = Modifier.padding(top = 8.dp, bottom = 12.dp),
            )
        }

        item(key = "header") {
            Text(
                text = stringResource(
                    R.string.n_videos_total,
                    videos.size,
                    totalSize.formatStorageSize(),
                ),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                ),
                modifier = Modifier.padding(bottom = 10.dp),
            )
        }

        items(rows.size, key = { "row_$it" }) { rowIndex ->
            AllVideosRow(
                files = rows[rowIndex],
                selectedPaths = selectedPaths,
                onToggle = onToggle,
                onPlay = onPlay,
            )
            Spacer(Modifier.size(8.dp))
        }
    }
}

@Composable
internal fun AllVideosRow(
    files: List<MediaFile>,
    selectedPaths: Set<String>,
    onToggle: (String) -> Unit,
    onPlay: (String) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        files.forEach { file ->
            MediaFileTile(
                modifier = Modifier.weight(1f),
                file = file,
                isVideo = true,
                isSelected = file.path in selectedPaths,
                onToggle = { onToggle(file.path) },
                onOpen = { onPlay(file.path) },
            )
        }
        repeat(VIDEO_COLUMNS - files.size) {
            Spacer(Modifier.weight(1f))
        }
    }
}
