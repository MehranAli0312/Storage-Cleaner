package com.phone.cleaner.junk.remover.storage.boost.ui.screens.tools.components

import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.ui.common.Icon3D
import com.phone.cleaner.junk.remover.storage.boost.ui.common.TileArrowBadge
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.common.tileCardSurface
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DGlyphFit
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.tools.model.ToolMenuItem

private val WideCardShape = RoundedCornerShape(12.dp)

@Composable
fun ToolWideCard(
    item: ToolMenuItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .bounceClick(onClick = onClick)
            .tileCardSurface(WideCardShape)
            .padding(start = 12.dp, top = 12.dp, end = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon3D(
            iconRes = item.glyphRes,
            palette = item.palette,
            size = 35.dp,
            glyphFit = Icon3DGlyphFit.FullFace,
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(item.titleRes),
                maxLines = 1,
                modifier = Modifier.basicMarquee(),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
            )
        }
        Spacer(Modifier.width(8.dp))
        TileArrowBadge(tint = item.palette.end)
    }
}
