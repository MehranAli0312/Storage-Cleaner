package com.example.alldoccompose.ui.screens.compress.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.alldoccompose.domain.models.MediaFile

@Composable
fun CompressMediaItem(
    modifier: Modifier = Modifier,
    cell: Int = 2,
    items: List<MediaFile>,
    onItemClick: (MediaFile) -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(cell),
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        items(items = items, key = { it.path }) { file ->
            CompressMediaGridCell(
                file = file,
                onClick = { onItemClick(file) },
            )
        }
    }
}
