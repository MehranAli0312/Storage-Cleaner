package com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkCategoryGroup
import com.phone.cleaner.junk.remover.storage.boost.ui.common.FloatingIcon3D
import com.phone.cleaner.junk.remover.storage.boost.ui.common.GradientHeroSurface
import com.phone.cleaner.junk.remover.storage.boost.ui.common.HERO_TRACK_ALPHA
import com.phone.cleaner.junk.remover.storage.boost.ui.common.HeroBodyText
import com.phone.cleaner.junk.remover.storage.boost.ui.common.HeroCaptionText
import com.phone.cleaner.junk.remover.storage.boost.ui.common.heroTextStyle
import com.phone.cleaner.junk.remover.storage.boost.ui.common.selectedItemsTitle
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.components.pressTilt
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models.homeStyle
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.models.legendRes
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.JunkCleanerUiState
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Green
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.GreenLight
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DVioletEnd
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize

private val HubGradient = listOf(AppMainColor, Icon3DVioletEnd)
private val CleanGradient = listOf(GreenLight, Green)
private val BarShape = RoundedCornerShape(5.dp)
private const val PERCENT_MAX = 100f
private const val IDLE_SEGMENT_ALPHA = 0.45f

private enum class JunkHeroMode { Scanning, Review, Clean }

@Composable
internal fun JunkCleanerHero(
    uiState: JunkCleanerUiState,
    modifier: Modifier = Modifier,
) {
    val foundBytes = uiState.categories.sumOf { it.totalSizeBytes }
    val mode = when {
        uiState.isScanning -> JunkHeroMode.Scanning
        foundBytes <= 0L -> JunkHeroMode.Clean
        else -> JunkHeroMode.Review
    }
    GradientHeroSurface(
        gradient = if (mode == JunkHeroMode.Clean) CleanGradient else HubGradient,
        modifier = modifier.pressTilt(),
    ) {
        AnimatedContent(
            targetState = mode,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "junkHeroMode",
        ) { target ->
            Column(modifier = Modifier.padding(18.dp)) {
                when (target) {
                    JunkHeroMode.Scanning -> ScanningSummary(uiState = uiState)
                    JunkHeroMode.Review -> ReviewSummary(uiState = uiState, foundBytes = foundBytes)
                    JunkHeroMode.Clean -> CleanSummary()
                }
            }
        }
    }
}

@Composable
private fun ScanningSummary(uiState: JunkCleanerUiState) {
    val progress by animateFloatAsState(
        targetValue = (uiState.scanProgress / PERCENT_MAX).coerceIn(0f, 1f),
        label = "junkHeroScan",
    )
    val stages = uiState.scanStages
    val currentIndex = stages.indexOfFirst { it !in uiState.completedScanStages }.coerceAtLeast(0)
    val currentStage = stages.getOrNull(currentIndex)
    HeroRow(iconRes = R.drawable.ic_hero_glyph_junk, palette = Icon3DPalette.Amber) {
        HeroCaptionText(text = stringResource(R.string.junk_hero_scanning))
        BigValue(text = stringResource(R.string.junk_scan_percent, uiState.scanProgress))
        HeroBodyText(
            text = stringResource(R.string.junk_hero_found_so_far, uiState.scannedSizeBytes.formatStorageSize()),
        )
    }
    ProgressTrack(progress = progress, modifier = Modifier.padding(top = 14.dp))
    if (currentStage != null) {
        Text(
            text = stringResource(
                R.string.junk_hero_step,
                stringResource(R.string.home_hero_stage_progress, currentIndex + 1, stages.size),
                stringResource(currentStage.homeStyle.titleRes),
            ),
            modifier = Modifier.padding(top = 10.dp),
            style = heroTextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ReviewSummary(uiState: JunkCleanerUiState, foundBytes: Long) {
    HeroRow(iconRes = R.drawable.ic_hero_glyph_junk, palette = Icon3DPalette.Amber) {
        HeroCaptionText(text = stringResource(R.string.junk_hero_ready))
        BigValue(text = uiState.totalSelectedSizeBytes.formatStorageSize())
        HeroBodyText(
            text = stringResource(
                R.string.junk_hero_summary,
                selectedItemsTitle(uiState.totalSelectedCount),
                foundBytes.formatStorageSize(),
            ),
        )
    }
    GroupShareBar(uiState = uiState, foundBytes = foundBytes, modifier = Modifier.padding(top = 14.dp))
    GroupLegend(uiState = uiState, modifier = Modifier.padding(top = 10.dp))
}

@Composable
private fun CleanSummary() {
    HeroRow(iconRes = R.drawable.ic_hero_glyph_check, palette = Icon3DPalette.Mint) {
        HeroCaptionText(text = stringResource(R.string.junk_hero_clean_caption))
        Text(
            text = stringResource(R.string.junk_hero_clean_title),
            modifier = Modifier.padding(top = 6.dp),
            style = heroTextStyle(fontSize = 24.sp, fontWeight = FontWeight.Black),
            maxLines = 2,
        )
        HeroBodyText(
            text = stringResource(R.string.junk_hero_clean_body),
            modifier = Modifier.padding(top = 6.dp),
            maxLines = 3,
        )
    }
}

@Composable
private fun HeroRow(
    iconRes: Int,
    palette: Icon3DPalette,
    content: @Composable () -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) { content() }
        FloatingIcon3D(iconRes = iconRes, palette = palette)
    }
}

@Composable
private fun BigValue(text: String) {
    Text(
        text = text,
        style = heroTextStyle(fontSize = 34.sp, fontWeight = FontWeight.Black),
        maxLines = 1,
    )
}

@Composable
private fun ProgressTrack(progress: Float, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(BarShape)
            .background(Color.White.copy(alpha = HERO_TRACK_ALPHA)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(progress)
                .clip(BarShape)
                .background(Color.White),
        )
    }
}

@Composable
private fun GroupShareBar(
    uiState: JunkCleanerUiState,
    foundBytes: Long,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(BarShape)
            .background(Color.White.copy(alpha = HERO_TRACK_ALPHA)),
    ) {
        JunkCategoryGroup.entries
            .filter { uiState.groupSizeBytes(it) > 0L }
            .forEach { group ->
                val hasSelection = uiState.categories.any { it.type.group == group && it.selectedIds.isNotEmpty() }
                Box(
                    modifier = Modifier
                        .weight(uiState.groupSizeBytes(group).toFloat() / foundBytes)
                        .fillMaxHeight()
                        .background(group.homeStyle.palette.start.copy(alpha = if (hasSelection) 1f else IDLE_SEGMENT_ALPHA)),
                )
            }
    }
}

@Composable
private fun GroupLegend(uiState: JunkCleanerUiState, modifier: Modifier = Modifier) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        JunkCategoryGroup.entries
            .filter { uiState.groupSizeBytes(it) > 0L }
            .forEach { group ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(group.homeStyle.palette.start),
                    )
                    Text(
                        text = stringResource(
                            R.string.junk_legend_count,
                            stringResource(group.legendRes),
                            uiState.groupSizeBytes(group).formatStorageSize(),
                        ),
                        modifier = Modifier.padding(start = 5.dp),
                        style = heroTextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                        maxLines = 1,
                    )
                }
            }
    }
}
