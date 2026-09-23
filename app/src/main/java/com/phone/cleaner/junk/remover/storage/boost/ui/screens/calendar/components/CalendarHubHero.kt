package com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarJunkCategory
import com.phone.cleaner.junk.remover.storage.boost.ui.common.Icon3D
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DGlyphFit
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.models.legendRes
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.models.palette
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.CalendarCleanerUiState
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Green
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.GreenLight
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DVioletEnd
import java.text.NumberFormat

internal val CalendarHubGradient = listOf(AppMainColor, Icon3DVioletEnd)
private val CalendarCleanGradient = listOf(GreenLight, Green)
private val SegmentShape = RoundedCornerShape(5.dp)
private val HeroIconBoxSize = 84.dp
private const val UNIT_ALPHA = 0.9f
private const val REST_TILT = -8f
private const val SWAY_TILT = 4f
private const val SWAY_DURATION_MS = 2400

private enum class HubHeroMode { Scanning, Found, Clean }

@Composable
internal fun CalendarHubHero(
    uiState: CalendarCleanerUiState,
    modifier: Modifier = Modifier,
) {
    val mode = when {
        uiState.isLoading -> HubHeroMode.Scanning
        uiState.totalCount == 0 -> HubHeroMode.Clean
        else -> HubHeroMode.Found
    }
    CalendarHeroSurface(
        gradient = if (mode == HubHeroMode.Clean) CalendarCleanGradient else CalendarHubGradient,
        modifier = modifier,
    ) {
        AnimatedContent(
            targetState = mode,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "calendarHubHero",
        ) { target ->
            Column(modifier = Modifier.padding(18.dp)) {
                when (target) {
                    HubHeroMode.Scanning -> ScanningSummary()
                    HubHeroMode.Found -> FoundSummary(uiState = uiState)
                    HubHeroMode.Clean -> HeroHeadline(
                        caption = stringResource(R.string.calendar_clean_caption),
                        title = stringResource(R.string.calendar_clean_title),
                        body = stringResource(R.string.calendar_clean_body),
                        iconRes = R.drawable.ic_hero_glyph_check,
                        palette = Icon3DPalette.Mint,
                        glyphFit = Icon3DGlyphFit.Centered,
                    )
                }
            }
        }
    }
}

@Composable
private fun ScanningSummary() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            HeroCaptionText(text = stringResource(R.string.calendar_hub_scanning))
            HeroBodyText(
                text = stringResource(R.string.calendar_hub_scanning_body),
                modifier = Modifier.padding(top = 6.dp),
                maxLines = 2,
            )
        }
        FloatingCalendarIcon()
    }
    LinearProgressIndicator(
        modifier = Modifier
            .padding(top = 14.dp)
            .fillMaxWidth()
            .height(10.dp)
            .clip(SegmentShape),
        color = Color.White,
        trackColor = Color.White.copy(alpha = HERO_TRACK_ALPHA),
    )
}

@Composable
private fun FoundSummary(uiState: CalendarCleanerUiState) {
    val numberFormat = NumberFormat.getIntegerInstance()
    val total = uiState.totalCount
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            HeroCaptionText(text = stringResource(R.string.calendar_hub_caption))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = numberFormat.format(total),
                    style = heroTextStyle(fontSize = 36.sp, fontWeight = FontWeight.Black),
                    maxLines = 1,
                )
                Text(
                    text = pluralStringResource(R.plurals.calendar_events_unit, total),
                    modifier = Modifier.padding(start = 6.dp, bottom = 7.dp),
                    style = heroTextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold, alpha = UNIT_ALPHA),
                    maxLines = 1,
                )
            }
            if (uiState.accountCount > 0) {
                HeroBodyText(
                    text = pluralStringResource(
                        R.plurals.calendar_hub_accounts,
                        uiState.accountCount,
                        numberFormat.format(uiState.accountCount),
                    ),
                )
            }
        }
        FloatingCalendarIcon()
    }
    CategoryShareBar(uiState = uiState, modifier = Modifier.padding(top = 14.dp))
    CategoryLegend(uiState = uiState, modifier = Modifier.padding(top = 10.dp))
}

@Composable
internal fun HeroHeadline(
    caption: String,
    title: String,
    body: String,
    @DrawableRes iconRes: Int,
    palette: Icon3DPalette,
    glyphFit: Icon3DGlyphFit,
    action: (@Composable () -> Unit)? = null,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            HeroCaptionText(text = caption)
            Text(
                text = title,
                modifier = Modifier.padding(top = 6.dp),
                style = heroTextStyle(fontSize = 24.sp, fontWeight = FontWeight.Black),
                maxLines = 2,
            )
            HeroBodyText(text = body, modifier = Modifier.padding(top = 8.dp), maxLines = 3)
            if (action != null) {
                Box(modifier = Modifier.padding(top = 14.dp)) { action() }
            }
        }
        FloatingCalendarIcon(iconRes = iconRes, palette = palette, glyphFit = glyphFit)
    }
}

@Composable
private fun FloatingCalendarIcon(
    @DrawableRes iconRes: Int = R.drawable.ic_tool_glyph_calendar_cleaner,
    palette: Icon3DPalette = Icon3DPalette.Indigo,
    glyphFit: Icon3DGlyphFit = Icon3DGlyphFit.FullFace,
) {
    val sway = rememberInfiniteTransition(label = "calendarIconSway")
    val tilt by sway.animateFloat(
        initialValue = REST_TILT,
        targetValue = REST_TILT + SWAY_TILT,
        animationSpec = infiniteRepeatable(
            animation = tween(SWAY_DURATION_MS, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "calendarIconTilt",
    )
    Box(
        modifier = Modifier.size(HeroIconBoxSize),
        contentAlignment = Alignment.Center,
    ) {
        Icon3D(
            iconRes = iconRes,
            palette = palette,
            size = 60.dp,
            glyphFit = glyphFit,
            modifier = Modifier.graphicsLayer { rotationZ = tilt },
        )
        Sparkle(modifier = Modifier.align(Alignment.TopStart), size = 14)
        Sparkle(modifier = Modifier
            .align(Alignment.CenterEnd)
            .offset(x = 4.dp), size = 10)
    }
}

@Composable
private fun Sparkle(modifier: Modifier, size: Int) {
    Icon(
        painter = painterResource(R.drawable.ic_hero_sparkle),
        contentDescription = null,
        tint = Color.White.copy(alpha = HERO_SECONDARY_ALPHA),
        modifier = modifier.size(size.dp),
    )
}

@Composable
private fun CategoryShareBar(
    uiState: CalendarCleanerUiState,
    modifier: Modifier = Modifier,
) {
    val total = uiState.totalCount
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(SegmentShape)
            .background(Color.White.copy(alpha = HERO_TRACK_ALPHA)),
    ) {
        if (total > 0) {
            CalendarJunkCategory.entries
                .filter { uiState.junk.count(it) > 0 }
                .forEach { category ->
                    Box(
                        modifier = Modifier
                            .weight(uiState.junk.count(category).toFloat() / total)
                            .fillMaxHeight()
                            .background(category.palette.start),
                    )
                }
        }
    }
}

@Composable
private fun CategoryLegend(
    uiState: CalendarCleanerUiState,
    modifier: Modifier = Modifier,
) {
    val numberFormat = NumberFormat.getIntegerInstance()
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CalendarJunkCategory.entries
            .filter { uiState.junk.count(it) > 0 }
            .forEach { category ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(category.palette.start),
                    )
                    Text(
                        text = stringResource(
                            R.string.calendar_legend_count,
                            stringResource(category.legendRes),
                            numberFormat.format(uiState.junk.count(category)),
                        ),
                        modifier = Modifier.padding(start = 5.dp),
                        style = heroTextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                        maxLines = 1,
                    )
                }
            }
    }
}
