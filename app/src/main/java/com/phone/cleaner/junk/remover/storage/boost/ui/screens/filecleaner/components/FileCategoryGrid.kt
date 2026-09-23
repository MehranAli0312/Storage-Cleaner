package com.phone.cleaner.junk.remover.storage.boost.ui.screens.filecleaner.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.Icon3D
import com.phone.cleaner.junk.remover.storage.boost.ui.common.TileArrowBadge
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.common.tileCardSurface
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.filecleaner.models.FileTypeGroup
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.filecleaner.models.style
import com.phone.cleaner.junk.remover.storage.boost.util.DocumentType
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import java.text.NumberFormat

private val TileShape = RoundedCornerShape(22.dp)
private const val GRID_COLUMNS = 3

@Composable
internal fun FileCategoryGrid(
    groups: List<FileTypeGroup>,
    onOpen: (DocumentType) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        groups.chunked(GRID_COLUMNS).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                row.forEach { group ->
                    FileCategoryTile(
                        group = group,
                        onClick = { onOpen(group.type) },
                        modifier = Modifier.weight(1f),
                    )
                }
                repeat(GRID_COLUMNS - row.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun FileCategoryTile(
    group: FileTypeGroup,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val style = group.type.style
    val colorScheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .tileCardSurface(TileShape)
            .bounceClick(onClick = onClick)
            .padding(12.dp),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Icon3D(iconRes = style.glyphRes, palette = style.palette, size = 40.dp)
            Spacer(modifier = Modifier.weight(1f))
            TileArrowBadge(tint = style.accent)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = stringResource(style.titleRes),
            style = MaterialTheme.typography.titleSmall.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = colorScheme.onBackground,
            ),
            maxLines = 1,
        )
        Text(
            text = pluralStringResource(
                R.plurals.wa_file_count,
                group.items.size,
                NumberFormat.getIntegerInstance().format(group.items.size),
            ),
            modifier = Modifier.padding(top = 2.dp),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                color = colorScheme.onSurfaceVariant,
            ),
            maxLines = 1,
        )
        Text(
            text = group.totalBytes.formatStorageSize(),
            modifier = Modifier.padding(top = 6.dp),
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 15.sp,
                fontWeight = FontWeight.Black,
                color = colorScheme.onBackground,
            ),
            maxLines = 1,
        )
    }
}
