package com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.components

import android.annotation.SuppressLint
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.Icon3D
import com.phone.cleaner.junk.remover.storage.boost.ui.common.TileArrowBadge
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.common.tileCardSurface
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DGlyphFit
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette

private val FixCardShape = RoundedCornerShape(24.dp)
private val FixCardPalette = Icon3DPalette.Violet

@Composable
fun FixMyPhoneCard(
    @SuppressLint("ModifierParameter") modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .bounceClick(onClick = onClick)
            .tileCardSurface(FixCardShape)
            .fixCardHalo()
            .padding(horizontal = 16.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon3D(
            iconRes = R.drawable.ic_tool_glyph_fix_phone,
            palette = FixCardPalette,
            size = 60.dp,
            glyphFit = Icon3DGlyphFit.FullFace,
        )
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.fix_my_phone),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
            )
            Text(
                text = stringResource(R.string.fix_my_phone_home_desc),
                modifier = Modifier.padding(top = 4.dp),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.5.sp,
                    lineHeight = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            )
        }
        Spacer(Modifier.width(10.dp))
        TileArrowBadge(tint = FixCardPalette.end)
    }
}

private fun Modifier.fixCardHalo(): Modifier = drawBehind {
    val centerFromStart = 35.dp.toPx()
    val centerX = if (layoutDirection == LayoutDirection.Rtl) size.width - centerFromStart else centerFromStart
    drawCircle(
        color = FixCardPalette.end.copy(alpha = 0.07f),
        radius = 75.dp.toPx(),
        center = Offset(centerX, centerFromStart),
    )
}
