package com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.Icon3D
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models.HomeJunkHeroStrip
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models.homeStyle
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import java.text.NumberFormat

private val StripShape = RoundedCornerShape(16.dp)
private val StripIconSize = 30.dp
private val StageIconSize = 28.dp
private val StatusDotSize = 26.dp
private val StageSegmentHeight = 5.dp

@Composable
fun HomeJunkHeroStripCard(
    strip: HomeJunkHeroStrip,
    onCacheAccessClick: () -> Unit,
    onDetailsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val extendedColors = AppTheme.extendedColors
    when (strip) {
        HomeJunkHeroStrip.Privacy -> StripRow(
            modifier = modifier,
            background = extendedColors.softAccentGreen,
            title = stringResource(R.string.home_hero_privacy_title),
            titleColor = extendedColors.onSoftAccentGreen,
            description = stringResource(R.string.home_hero_privacy_desc),
            leading = { GreenCheckDot() },
        )

        HomeJunkHeroStrip.Clean -> StripRow(
            modifier = modifier,
            background = extendedColors.softAccentGreen,
            title = stringResource(R.string.home_hero_clean_desc),
            titleColor = extendedColors.onSoftAccentGreen,
            description = stringResource(R.string.home_hero_privacy_desc),
            leading = { GreenCheckDot() },
        )

        HomeJunkHeroStrip.CacheAccess -> StripRow(
            modifier = modifier.bounceClick(onClick = onCacheAccessClick),
            background = colorScheme.tertiaryContainer,
            title = stringResource(R.string.home_hero_cache_title),
            titleColor = colorScheme.onBackground,
            description = stringResource(R.string.home_hero_cache_desc),
            leading = {
                Icon3D(
                    iconRes = R.drawable.ic_hero_glyph_cache,
                    palette = Icon3DPalette.Violet,
                    size = StripIconSize,
                )
            },
            trailing = {
                StripAction(
                    label = stringResource(R.string.home_hero_enable),
                    color = colorScheme.onTertiaryContainer,
                )
            },
        )

        is HomeJunkHeroStrip.Summary -> StripRow(
            modifier = modifier.bounceClick(onClick = onDetailsClick),
            background = colorScheme.background,
            title = pluralStringResource(
                R.plurals.home_hero_items_found,
                strip.itemCount,
                NumberFormat.getIntegerInstance().format(strip.itemCount),
            ),
            titleColor = colorScheme.onBackground,
            description = pluralStringResource(
                R.plurals.home_hero_items_categories,
                strip.categoryCount,
                strip.categoryCount,
            ),
            trailing = {
                StripAction(
                    label = stringResource(R.string.home_hero_details),
                    color = colorScheme.primary,
                )
            },
        )

        is HomeJunkHeroStrip.Scanning -> ScanningStrip(strip = strip, modifier = modifier)
    }
}

@Composable
private fun StripRow(
    background: Color,
    title: String,
    titleColor: Color,
    description: String,
    modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(StripShape)
            .background(background)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) {
            leading()
            Spacer(modifier = Modifier.width(10.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            StripTitle(text = title, color = titleColor)
            Spacer(modifier = Modifier.height(2.dp))
            StripDescription(text = description)
        }
        if (trailing != null) {
            Spacer(modifier = Modifier.width(8.dp))
            trailing()
        }
    }
}

@Composable
private fun ScanningStrip(
    strip: HomeJunkHeroStrip.Scanning,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val extendedColors = AppTheme.extendedColors
    val stageStyle = strip.activeStage.homeStyle

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(StripShape)
            .background(colorScheme.background)
            .border(1.dp, colorScheme.primary.copy(alpha = 0.12f), StripShape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.home_hero_now_scanning),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    lineHeight = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp,
                    color = colorScheme.onSurfaceVariant,
                ),
                maxLines = 1,
            )
            Text(
                text = stringResource(R.string.home_hero_stage_progress, strip.activeStep, strip.stages.size),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    lineHeight = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colorScheme.onSurfaceVariant,
                ),
                maxLines = 1,
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon3D(
                iconRes = stageStyle.glyphRes,
                palette = stageStyle.palette,
                size = StageIconSize,
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                StripTitle(text = stringResource(stageStyle.titleRes), color = colorScheme.onBackground)
                Spacer(modifier = Modifier.height(2.dp))
                StripDescription(text = stringResource(stageStyle.descriptionRes))
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            strip.stages.forEach { stage ->
                val color = when {
                    stage in strip.completedStages -> extendedColors.accentGreen
                    stage == strip.activeStage -> colorScheme.primary
                    else -> extendedColors.pedestalShade
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(StageSegmentHeight)
                        .clip(CircleShape)
                        .background(color),
                )
            }
        }
    }
}

@Composable
private fun StripTitle(text: String, color: Color) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge.copy(
            fontSize = 12.sp,
            lineHeight = 15.sp,
            fontWeight = FontWeight.Bold,
            color = color,
        ),
        maxLines = 1,
        modifier = Modifier.basicMarquee(),
    )
}

@Composable
private fun StripDescription(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(
            fontSize = 11.sp,
            lineHeight = 13.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
        maxLines = 1,
        modifier = Modifier.basicMarquee(),
    )
}

@Composable
private fun StripAction(label: String, color: Color) {
    Text(
        text = label,
        style = MaterialTheme.typography.labelLarge.copy(
            fontSize = 12.sp,
            lineHeight = 15.sp,
            fontWeight = FontWeight.Bold,
            color = color,
        ),
        maxLines = 1,
    )
}

@Composable
private fun GreenCheckDot() {
    val extendedColors = AppTheme.extendedColors
    Box(
        modifier = Modifier
            .size(StatusDotSize)
            .background(extendedColors.accentGreen, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_check_mark),
            contentDescription = null,
            tint = extendedColors.onAccentGreen,
            modifier = Modifier.size(14.dp),
        )
    }
}
