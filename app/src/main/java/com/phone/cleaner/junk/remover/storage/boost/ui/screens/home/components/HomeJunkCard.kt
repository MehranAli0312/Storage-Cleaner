package com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.components

import android.annotation.SuppressLint
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkCategoryGroup
import com.phone.cleaner.junk.remover.storage.boost.domain.models.StorageSpecs
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.common.tileCardSurface
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models.HomeJunkRingSegment
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models.HomeJunkRingValue
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models.homeJunkHeroStrip
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models.homeJunkRingValue
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models.homeJunkTileValue
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models.homeStyle
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.JunkCleanerUiState
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import com.phone.cleaner.junk.remover.storage.boost.util.roundedDeviceCapacity

private val CardShape = RoundedCornerShape(28.dp)
private val ChipShape = RoundedCornerShape(13.dp)
private val ActionShape = RoundedCornerShape(22.dp)
private val ActionHeight = 44.dp
private val GaugeSize = 136.dp

private const val ARROW_NUDGE_MILLIS = 900
private const val ARROW_NUDGE_DP = 4f

@Composable
fun HomeJunkCard(
    uiState: JunkCleanerUiState,
    storageSpecs: StorageSpecs?,
    hasStorageAccess: Boolean,
    @SuppressLint("ModifierParameter") modifier: Modifier = Modifier,
    onStorageAccessClick: () -> Unit,
    onAutomationAccessClick: () -> Unit,
    onRescanClick: () -> Unit,
    onClick: () -> Unit,
) {
    var scanAttentionTrigger by remember { mutableIntStateOf(0) }
    val ringValue = homeJunkRingValue(
        hasStorageAccess = hasStorageAccess,
        isScanning = uiState.isScanning,
        scanProgress = uiState.scanProgress,
        segments = JunkCategoryGroup.entries.map { group ->
            HomeJunkRingSegment(group = group, bytes = uiState.groupSizeBytes(group))
        },
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .tileCardSurface(CardShape)
            .clickable {
                when {
                    uiState.isScanning -> scanAttentionTrigger++
                    !hasStorageAccess -> onStorageAccessClick()
                    else -> onClick()
                }
            }
            .padding(16.dp),
    ) {
        HeroHeader(storageSpecs = storageSpecs, ringValue = ringValue)

        Spacer(modifier = Modifier.height(16.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            HomeJunkScanRing(
                value = ringValue,
                size = GaugeSize,
                attentionTrigger = scanAttentionTrigger,
            )

            Spacer(modifier = Modifier.width(16.dp))

            HeroSummary(
                ringValue = ringValue,
                uiState = uiState,
                modifier = Modifier.weight(1f),
                onStorageAccessClick = onStorageAccessClick,
                onRescanClick = onRescanClick,
                onCleanClick = onClick,
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        HomeJunkHeroStripCard(
            strip = homeJunkHeroStrip(uiState = uiState, hasStorageAccess = hasStorageAccess),
            onCacheAccessClick = onAutomationAccessClick,
            onDetailsClick = onClick,
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            JunkCategoryGroup.entries.forEach { group ->
                val isAutoClean = group == JunkCategoryGroup.AUTO_CLEAN
                HomeJunkStatTile(
                    modifier = Modifier.weight(1f),
                    style = group.homeStyle,
                    value = homeJunkTileValue(
                        hasAccess = if (isAutoClean) uiState.canScanAutomation else hasStorageAccess,
                        isScanning = uiState.isScanning,
                        isGroupScanned = uiState.isGroupScanned(group),
                        sizeBytes = uiState.groupSizeBytes(group),
                    ),
                    onPermissionClick = if (isAutoClean) onAutomationAccessClick else onStorageAccessClick,
                )
            }
        }
    }
}

@Composable
private fun HeroHeader(
    storageSpecs: StorageSpecs?,
    ringValue: HomeJunkRingValue,
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(R.drawable.ic_hero_sparkle),
                    contentDescription = null,
                    tint = colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.smart_cleaning),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 16.sp,
                        lineHeight = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = colorScheme.onBackground,
                    ),
                    maxLines = 1,
                    modifier = Modifier.basicMarquee(),
                )
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = storageSpecs.usageLabel(),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 12.sp,
                    lineHeight = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.onSurfaceVariant,
                ),
                maxLines = 1,
                modifier = Modifier.basicMarquee(),
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        StatusChip(ringValue = ringValue)
    }
}

@Composable
private fun StatusChip(ringValue: HomeJunkRingValue) {
    val colorScheme = MaterialTheme.colorScheme
    val extendedColors = AppTheme.extendedColors
    val (label, background, content, dot) = when (ringValue) {
        HomeJunkRingValue.PermissionRequired -> ChipColors(
            stringResource(R.string.home_hero_status_access_needed),
            extendedColors.softAccentOrange,
            extendedColors.onSoftAccentOrange,
            extendedColors.accentOrange,
        )

        is HomeJunkRingValue.Scanning -> ChipColors(
            stringResource(R.string.home_hero_status_scanning, ringValue.progress),
            colorScheme.primaryContainer,
            colorScheme.onPrimaryContainer,
            colorScheme.primary,
        )

        is HomeJunkRingValue.Result -> ChipColors(
            stringResource(
                if (ringValue.isClean) R.string.home_hero_status_clean else R.string.home_hero_status_complete,
            ),
            extendedColors.softAccentGreen,
            extendedColors.onSoftAccentGreen,
            extendedColors.accentGreen,
        )
    }
    Row(
        modifier = Modifier
            .clip(ChipShape)
            .background(background)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Spacer(
            modifier = Modifier
                .size(7.dp)
                .background(dot, CircleShape),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                lineHeight = 13.sp,
                fontWeight = FontWeight.Bold,
                color = content,
            ),
            maxLines = 1,
        )
    }
}

@Composable
private fun HeroSummary(
    ringValue: HomeJunkRingValue,
    uiState: JunkCleanerUiState,
    onStorageAccessClick: () -> Unit,
    onRescanClick: () -> Unit,
    onCleanClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val extendedColors = AppTheme.extendedColors
    Column(modifier = modifier) {
        when (ringValue) {
            HomeJunkRingValue.PermissionRequired -> {
                SummaryText(
                    label = stringResource(R.string.home_hero_locked_label),
                    value = stringResource(R.string.home_hero_locked_value),
                    description = stringResource(R.string.home_hero_locked_desc),
                )
                SummaryAction(
                    label = stringResource(R.string.allow_access),
                    style = ActionStyle.Primary,
                    leadingIcon = R.drawable.ic_hero_lock_small,
                    onClick = onStorageAccessClick,
                )
            }

            is HomeJunkRingValue.Scanning -> {
                SummaryText(
                    label = stringResource(R.string.home_hero_found_so_far),
                    value = uiState.scannedSizeBytes.formatStorageSize(),
                    description = stringResource(R.string.home_hero_scanning_desc),
                    valueColor = colorScheme.primary,
                )
                SummaryAction(
                    label = stringResource(R.string.scanning),
                    style = ActionStyle.Busy,
                    onClick = {},
                )
            }

            is HomeJunkRingValue.Result -> if (ringValue.isClean) {
                SummaryText(
                    label = stringResource(R.string.home_hero_found_label),
                    value = 0L.formatStorageSize(),
                    description = stringResource(R.string.home_hero_clean_title),
                    valueColor = extendedColors.accentGreen,
                )
                SummaryAction(
                    label = stringResource(R.string.home_hero_scan_again),
                    style = ActionStyle.Outline,
                    leadingIcon = R.drawable.ic_hero_refresh,
                    onClick = onRescanClick,
                )
            } else {
                SummaryText(
                    label = stringResource(R.string.home_hero_found_label),
                    value = ringValue.totalBytes.formatStorageSize(),
                    description = stringResource(
                        R.string.home_hero_selected_desc,
                        uiState.totalSelectedSizeBytes.formatStorageSize(),
                    ),
                )
                SummaryAction(
                    label = stringResource(R.string.clean_now),
                    style = ActionStyle.Primary,
                    showArrow = true,
                    onClick = onCleanClick,
                )
            }
        }
    }
}

@Composable
private fun SummaryText(
    label: String,
    value: String,
    description: String,
    valueColor: Color = MaterialTheme.colorScheme.onBackground,
) {
    val colorScheme = MaterialTheme.colorScheme
    Text(
        text = label,
        style = MaterialTheme.typography.labelLarge.copy(
            fontSize = 12.sp,
            lineHeight = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = colorScheme.onSurfaceVariant,
        ),
        maxLines = 1,
        modifier = Modifier.basicMarquee(),
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
        text = value,
        style = MaterialTheme.typography.headlineSmall.copy(
            fontSize = 26.sp,
            lineHeight = 30.sp,
            fontWeight = FontWeight.Black,
            color = valueColor,
        ),
        maxLines = 1,
        modifier = Modifier.basicMarquee(),
    )
    Spacer(modifier = Modifier.height(2.dp))
    Text(
        text = description,
        style = MaterialTheme.typography.labelSmall.copy(
            fontSize = 11.5.sp,
            lineHeight = 14.sp,
            fontWeight = FontWeight.Medium,
            color = colorScheme.onSurfaceVariant,
        ),
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
    )
    Spacer(modifier = Modifier.height(12.dp))
}

private enum class ActionStyle { Primary, Busy, Outline }

@Composable
private fun SummaryAction(
    label: String,
    style: ActionStyle,
    onClick: () -> Unit,
    @DrawableRes leadingIcon: Int? = null,
    showArrow: Boolean = false,
) {
    val colorScheme = MaterialTheme.colorScheme
    val contentColor = when (style) {
        ActionStyle.Primary -> colorScheme.onPrimary
        ActionStyle.Busy -> colorScheme.onPrimaryContainer
        ActionStyle.Outline -> colorScheme.onBackground
    }
    val container = when (style) {
        ActionStyle.Primary -> Modifier
            .shadow(8.dp, ActionShape, spotColor = colorScheme.primary, ambientColor = colorScheme.primary)
            .clip(ActionShape)
            .background(colorScheme.primary)

        ActionStyle.Busy -> Modifier
            .clip(ActionShape)
            .background(colorScheme.primaryContainer)

        ActionStyle.Outline -> Modifier
            .clip(ActionShape)
            .border(1.5.dp, AppTheme.extendedColors.cardBorder, ActionShape)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(ActionHeight)
            .then(container)
            .bounceClick(enabled = style != ActionStyle.Busy, onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (style == ActionStyle.Busy) {
            CircularProgressIndicator(
                modifier = Modifier.size(14.dp),
                strokeWidth = 2.dp,
                color = colorScheme.primary,
                trackColor = colorScheme.primary.copy(alpha = 0.2f),
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        if (leadingIcon != null) {
            Icon(
                painter = painterResource(leadingIcon),
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(15.dp),
            )
            Spacer(modifier = Modifier.width(7.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 13.5.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.Bold,
                color = contentColor,
            ),
            maxLines = 1,
            modifier = Modifier.basicMarquee(),
        )
        if (showArrow) {
            Spacer(modifier = Modifier.width(8.dp))
            NudgingArrow(tint = contentColor)
        }
    }
}

@Composable
private fun NudgingArrow(tint: Color) {
    val nudge by rememberInfiniteTransition(label = "heroCleanArrow").animateFloat(
        initialValue = 0f,
        targetValue = ARROW_NUDGE_DP,
        animationSpec = infiniteRepeatable(
            animation = tween(ARROW_NUDGE_MILLIS, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "heroCleanArrowNudge",
    )
    Icon(
        painter = painterResource(R.drawable.ic_arrow_forward),
        contentDescription = null,
        tint = tint,
        modifier = Modifier
            .size(18.dp)
            .offset(x = nudge.dp),
    )
}

private data class ChipColors(
    val label: String,
    val background: Color,
    val content: Color,
    val dot: Color,
)

@Composable
private fun StorageSpecs?.usageLabel(): String {
    if (this == null || totalBytes <= 0L) {
        return ""
    }
    return stringResource(
        R.string.home_junk_storage_usage,
        usedBytes.formatStorageSize(),
        totalBytes.roundedDeviceCapacity().formatStorageSize(),
    )
}
