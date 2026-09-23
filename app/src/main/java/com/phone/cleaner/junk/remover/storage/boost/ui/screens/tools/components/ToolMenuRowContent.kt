package com.phone.cleaner.junk.remover.storage.boost.ui.screens.tools.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.tools.model.ToolMenuItem
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.tools.model.ToolMenuRow

@Composable
fun ToolMenuRowContent(
    row: ToolMenuRow,
    onItemClick: (ToolMenuItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    when (row) {
        is ToolMenuRow.Wide -> ToolWideCard(
            item = row.item,
            onClick = { onItemClick(row.item) },
            modifier = modifier,
        )

        is ToolMenuRow.Grid -> Row(
            modifier = modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            row.items.forEach { item ->
                ToolGridTile(
                    item = item,
                    onClick = { onItemClick(item) },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
            }
            if (row.items.size == 1) {
                Spacer(Modifier.weight(1f))
            }
        }
    }
}
