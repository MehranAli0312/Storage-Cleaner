package com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.components

import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.WhatsAppMediaEntity
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.common.tileCardSurface
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.models.style
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize

private val CardShape = RoundedCornerShape(24.dp)

@Composable
internal fun WaLargestFilesCard(
    items: List<WhatsAppMediaEntity>,
    onOpen: (WhatsAppMediaEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (items.isEmpty()) return
    Column(
        modifier = modifier
            .fillMaxWidth()
            .tileCardSurface(CardShape)
            .padding(vertical = 4.dp),
    ) {
        items.forEachIndexed { index, entity ->
            LargestFileRow(entity = entity, onClick = { onOpen(entity) })
            if (index < items.lastIndex) {
                HorizontalDivider(
                    modifier = Modifier.padding(start = 74.dp, end = 16.dp),
                    color = AppTheme.extendedColors.stroke,
                )
            }
        }
    }
}

@Composable
private fun LargestFileRow(
    entity: WhatsAppMediaEntity,
    onClick: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .bounceClick(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        WaEntityThumb(entity = entity, size = 44.dp)
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = entity.name,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onBackground,
                ),
                maxLines = 1,
                overflow = TextOverflow.MiddleEllipsis,
            )
            Text(
                text = stringResource(
                    R.string.wa_file_meta,
                    stringResource(entity.mediaType.style.titleRes),
                    stringResource(if (entity.isSent) R.string.wa_sent else R.string.wa_received),
                    entity.readableDate,
                ),
                modifier = Modifier.padding(top = 3.dp).basicMarquee(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.onSurfaceVariant,
                ),
                maxLines = 1,
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = entity.sizeInBytes.formatStorageSize(),
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = colorScheme.onBackground,
            ),
        )
    }
}
