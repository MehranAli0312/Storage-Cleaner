package com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.models.OnboardStat
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.models.OnboardStatTone
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.BlueLight
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Green
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.GreenLight
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Orange
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.OrangeLight
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.PurpleDeep
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.PurpleLight
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.White
import com.phone.cleaner.junk.remover.storage.boost.util.bidiIsolate

private val ChipShape = RoundedCornerShape(16.dp)
private val TileShape = RoundedCornerShape(10.dp)

@Composable
internal fun OnboardStatChip(
    stat: OnboardStat,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.extendedColors
    Row(
        modifier = modifier
            .shadow(
                elevation = 14.dp,
                shape = ChipShape,
                ambientColor = colors.contactShadow,
                spotColor = colors.contactShadow,
            )
            .clip(ChipShape)
            .background(colors.glassSurface)
            .border(1.dp, colors.glassBorder, ChipShape)
            .padding(start = 10.dp, top = 10.dp, end = 14.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(TileShape)
                .background(stat.tone.tileBrush())
                .border(1.dp, White.copy(alpha = 0.35f), TileShape),
        ) {
            Image(
                painter = painterResource(stat.iconRes),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(
                text = stringResource(stat.labelRes),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
            Text(
                text = stringResource(stat.valueRes).bidiIsolate(),
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                maxLines = 1,
            )
        }
    }
}

private fun OnboardStatTone.tileBrush(): Brush = Brush.linearGradient(
    colors = when (this) {
        OnboardStatTone.Orange -> listOf(OrangeLight, Orange)
        OnboardStatTone.Green -> listOf(GreenLight, Green)
        OnboardStatTone.Blue -> listOf(BlueLight, AppMainColor)
        OnboardStatTone.Purple -> listOf(PurpleLight, PurpleDeep)
    },
)
