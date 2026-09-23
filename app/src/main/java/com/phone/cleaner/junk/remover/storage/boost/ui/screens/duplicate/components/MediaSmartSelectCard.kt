package com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppSwitch
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.common.tileCardSurface
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme

private val SmartCardShape = RoundedCornerShape(18.dp)
private const val ACTIVE_BORDER_ALPHA = 0.35f

@Composable
internal fun MediaSmartSelectCard(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val primary = MaterialTheme.colorScheme.primary
    val colors = AppTheme.extendedColors
    val badgeColor by animateColorAsState(if (checked) primary else colors.softAccent, label = "smartBadge")
    val glyphColor by animateColorAsState(if (checked) Color.White else primary, label = "smartGlyph")
    val borderColor by animateColorAsState(
        if (checked) primary.copy(alpha = ACTIVE_BORDER_ALPHA) else Color.Transparent,
        label = "smartBorder",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .tileCardSurface(SmartCardShape)
            .border(1.dp, borderColor, SmartCardShape)
            .bounceClick { onCheckedChange(!checked) }
            .padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(badgeColor),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_hero_sparkle),
                contentDescription = null,
                tint = glyphColor,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.media_group_keep_best_title),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(R.string.media_group_keep_best_subtitle),
                modifier = Modifier.padding(top = 2.dp),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        AppSwitch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
