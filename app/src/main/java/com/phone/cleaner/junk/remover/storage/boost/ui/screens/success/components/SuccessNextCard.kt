package com.phone.cleaner.junk.remover.storage.boost.ui.screens.success.components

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
import com.phone.cleaner.junk.remover.storage.boost.ui.common.Icon3D
import com.phone.cleaner.junk.remover.storage.boost.ui.common.TileArrowBadge
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.common.tileCardSurface
import com.phone.cleaner.junk.remover.storage.boost.ui.models.CleanerSuccessItem
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DGlyphFit
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme

@Composable
internal fun SuccessNextCard(
    items: List<CleanerSuccessItem>,
    onItemClick: (CleanerSuccessItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .tileCardSurface(RoundedCornerShape(22.dp))
            .padding(horizontal = 6.dp, vertical = 6.dp),
    ) {
        items.forEachIndexed { index, item ->
            NextRow(item = item, onClick = { onItemClick(item) })
            if (index < items.lastIndex) {
                HorizontalDivider(
                    modifier = Modifier.padding(start = 68.dp, end = 12.dp),
                    color = AppTheme.extendedColors.stroke,
                )
            }
        }
    }
}

@Composable
private fun NextRow(item: CleanerSuccessItem, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .bounceClick(pressedScale = 0.98f, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon3D(
            iconRes = item.glyphRes,
            palette = item.palette,
            size = 44.dp,
            glyphFit = Icon3DGlyphFit.FullFace,
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(item.titleRes),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
                maxLines = 1,
            )
            Text(
                text = stringResource(item.descriptionRes),
                modifier = Modifier.padding(top = 2.dp),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        TileArrowBadge(tint = MaterialTheme.colorScheme.primary)
    }
}
