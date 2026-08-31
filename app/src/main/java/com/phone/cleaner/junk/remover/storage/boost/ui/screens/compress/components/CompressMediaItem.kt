package com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile

@Composable
fun CompressMediaItem(
    modifier: Modifier = Modifier,
    cell: Int = 2,
    items: List<MediaFile>,
    onItemClick: (MediaFile) -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(cell),
        modifier = modifier.fillMaxWidth().padding(bottom = 20.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        items(items = items, key = { it.path }) { file ->
            CompressMediaGridCell(
                file = file,
                onClick = { onItemClick(file) },
            )
        }
    }
}
