package com.phone.cleaner.junk.remover.storage.boost.ui.screens.battery.components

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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.ui.common.Icon3D
import com.phone.cleaner.junk.remover.storage.boost.ui.common.tileCardSurface
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.battery.models.style
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.BatteryTip
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme

private val CardShape = RoundedCornerShape(24.dp)
private const val MAX_TIPS = 3

@Composable
internal fun BatteryTipsCard(
    tips: List<BatteryTip>,
    modifier: Modifier = Modifier,
) {
    val visible = tips.take(MAX_TIPS)
    if (visible.isEmpty()) return

    Column(
        modifier = modifier
            .fillMaxWidth()
            .tileCardSurface(CardShape)
            .padding(vertical = 4.dp),
    ) {
        visible.forEachIndexed { index, tip ->
            val style = tip.style
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon3D(
                    iconRes = style.icon.glyphRes,
                    palette = style.icon.palette,
                    size = 34.dp,
                )
                Spacer(modifier = Modifier.width(14.dp))
                Text(
                    text = stringResource(style.textRes),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.5.sp,
                        lineHeight = 17.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onBackground,
                    ),
                )
            }
            if (index < visible.lastIndex) {
                HorizontalDivider(
                    modifier = Modifier.padding(start = 64.dp, end = 16.dp),
                    color = AppTheme.extendedColors.stroke,
                )
            }
        }
    }
}
