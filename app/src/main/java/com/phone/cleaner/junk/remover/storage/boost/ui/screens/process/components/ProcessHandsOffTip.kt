package com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.components

import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.Icon3D
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme

private val TipShape = RoundedCornerShape(20.dp)

@Composable
internal fun ProcessHandsOffTip(modifier: Modifier = Modifier) {
    val colors = AppTheme.extendedColors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(TipShape)
            .background(colors.softAccentOrange)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon3D(
            iconRes = R.drawable.ic_battery_glyph_tip,
            palette = Icon3DPalette.Amber,
            size = 40.dp,
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column {
            Text(
                text = stringResource(R.string.junk_hands_off_title),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSoftAccentOrange,
                ),
            )
            Text(
                text = stringResource(R.string.automatic_mode_message),
                modifier = Modifier.padding(top = 2.dp),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            )
        }
    }
}
