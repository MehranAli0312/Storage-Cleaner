package com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.components

import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkCategory
import com.phone.cleaner.junk.remover.storage.boost.ui.common.Icon3D
import com.phone.cleaner.junk.remover.storage.boost.ui.common.ListCardPosition
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.common.cardShape
import com.phone.cleaner.junk.remover.storage.boost.ui.common.hasBottomEdge
import com.phone.cleaner.junk.remover.storage.boost.ui.common.hasTopEdge
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.models.style
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppSecondaryColor
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.FixLuxuryGold
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.brandGradientBackground

private val ProTagShape = RoundedCornerShape(8.dp)
private val UnlockShape = RoundedCornerShape(14.dp)
private val IconSize = 38.dp
private val LockBadgeSize = 18.dp
private const val PRO_TINT_ALPHA = 0.1f

private val ProTint = Brush.horizontalGradient(
    listOf(
        AppMainColor.copy(alpha = PRO_TINT_ALPHA),
        AppSecondaryColor.copy(alpha = PRO_TINT_ALPHA),
    ),
)

@Composable
internal fun JunkProLockedRow(
    category: JunkCategory,
    position: ListCardPosition,
    onUnlockClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(position.cardShape())
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .background(ProTint)
            .bounceClick(pressedScale = 0.99f, onClick = onUnlockClick)
            .padding(
                start = 14.dp,
                end = 14.dp,
                top = if (position.hasTopEdge) 16.dp else 10.dp,
                bottom = if (position.hasBottomEdge) 16.dp else 10.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ProLockedIcon(category = category)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(category.type.titleRes),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    ),
                    maxLines = 1,
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .basicMarquee(),
                )
                Spacer(modifier = Modifier.width(6.dp))
                ProTag()
            }
            category.type.subtitleRes?.let { subtitleRes ->
                Text(
                    text = stringResource(subtitleRes),
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .basicMarquee(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                    maxLines = 1,
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        UnlockPill(onClick = onUnlockClick)
    }
}

@Composable
private fun ProLockedIcon(category: JunkCategory) {
    Box {
        Icon3D(
            iconRes = category.type.style.glyphRes,
            palette = category.type.style.palette,
            size = IconSize,
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 4.dp, y = (-2).dp)
                .size(LockBadgeSize)
                .border(2.dp, MaterialTheme.colorScheme.secondaryContainer, CircleShape)
                .padding(1.dp)
                .brandGradientBackground(CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_hero_lock_small),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(10.dp),
            )
        }
    }
}

@Composable
private fun ProTag() {
    Row(
        modifier = Modifier
            .brandGradientBackground(ProTagShape)
            .padding(start = 5.dp, end = 6.dp, top = 2.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_pro_glyph_crown),
            contentDescription = null,
            tint = FixLuxuryGold,
            modifier = Modifier.size(10.dp),
        )
        Spacer(modifier = Modifier.width(2.dp))
        Text(
            text = stringResource(R.string.junk_pro_tag),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.sp,
                lineHeight = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.4.sp,
                color = Color.White,
            ),
            maxLines = 1,
        )
    }
}

@Composable
private fun UnlockPill(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(UnlockShape)
            .brandGradientBackground(UnlockShape)
            .bounceClick(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(R.string.junk_pro_unlock),
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            ),
            maxLines = 1,
        )
    }
}
