package com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.Icon3D
import com.phone.cleaner.junk.remover.storage.boost.ui.common.ShimmerBlock
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.common.rememberAppShimmer
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models.HomeJunkGroupStyle
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models.HomeJunkTileValue
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import com.valentinilk.shimmer.shimmer

private val TileShape = RoundedCornerShape(18.dp)
private val TileIconSize = 34.dp
private val BadgeSize = 16.dp
private val AccentDotSize = 8.dp
private val ValueSlotHeight = 22.dp
private val ScanningPlaceholderWidth = 56.dp
private val ScanningPlaceholderHeight = 10.dp
private val AllowChipShape = RoundedCornerShape(10.dp)

@Composable
fun HomeJunkStatTile(
    style: HomeJunkGroupStyle,
    value: HomeJunkTileValue,
    modifier: Modifier = Modifier,
    onPermissionClick: () -> Unit = {},
) {
    Column(
        modifier = modifier
            .clip(TileShape)
            .background(MaterialTheme.colorScheme.background)
            .padding(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Icon3D(
                iconRes = style.glyphRes,
                palette = style.palette,
                size = TileIconSize,
            )
            TileBadge(value = value, style = style)
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(style.titleRes),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                lineHeight = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
            maxLines = 1,
            modifier = Modifier.basicMarquee(),
        )

        Spacer(modifier = Modifier.height(4.dp))

        Box(
            modifier = Modifier.height(ValueSlotHeight),
            contentAlignment = Alignment.CenterStart,
        ) {
            when (value) {
                HomeJunkTileValue.PermissionRequired -> AllowChip(onClick = onPermissionClick)
                HomeJunkTileValue.Scanning -> ScanningPlaceholder()
                HomeJunkTileValue.Empty -> TileValueText(
                    text = 0L.formatStorageSize(),
                    color = AppTheme.extendedColors.accentGreen,
                )

                is HomeJunkTileValue.Size -> TileValueText(
                    text = value.bytes.formatStorageSize(),
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
        }
    }
}

@Composable
private fun TileBadge(
    value: HomeJunkTileValue,
    style: HomeJunkGroupStyle,
) {
    when (value) {
        is HomeJunkTileValue.Size -> Box(
            modifier = Modifier
                .padding(top = 4.dp)
                .size(AccentDotSize)
                .background(style.accent, CircleShape),
        )

        HomeJunkTileValue.Scanning -> CircularProgressIndicator(
            modifier = Modifier.size(12.dp),
            strokeWidth = 2.dp,
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.primaryContainer,
        )

        HomeJunkTileValue.Empty -> Box(
            modifier = Modifier
                .size(BadgeSize)
                .background(AppTheme.extendedColors.softAccentGreen, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_check_mark),
                contentDescription = null,
                tint = AppTheme.extendedColors.accentGreen,
                modifier = Modifier.size(10.dp),
            )
        }

        HomeJunkTileValue.PermissionRequired -> Unit
    }
}

@Composable
private fun TileValueText(
    text: String,
    color: Color,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall.copy(
            fontSize = 15.sp,
            lineHeight = 18.sp,
            fontWeight = FontWeight.Black,
            color = color,
        ),
        maxLines = 1,
        modifier = Modifier.basicMarquee(),
    )
}

@Composable
private fun AllowChip(onClick: () -> Unit) {
    val extendedColors = AppTheme.extendedColors
    Row(
        modifier = Modifier
            .clip(AllowChipShape)
            .background(extendedColors.softAccentOrange)
            .bounceClick(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_hero_lock_small),
            contentDescription = null,
            tint = extendedColors.onSoftAccentOrange,
            modifier = Modifier.size(11.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = stringResource(R.string.home_hero_allow),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.5.sp,
                lineHeight = 12.sp,
                fontWeight = FontWeight.Bold,
                color = extendedColors.onSoftAccentOrange,
            ),
            maxLines = 1,
        )
    }
}

@Composable
private fun ScanningPlaceholder() {
    val shimmer = rememberAppShimmer()
    ShimmerBlock(
        modifier = Modifier
            .width(ScanningPlaceholderWidth)
            .height(ScanningPlaceholderHeight)
            .shimmer(shimmer),
        corner = ScanningPlaceholderHeight,
    )
}
