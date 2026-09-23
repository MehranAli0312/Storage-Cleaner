package com.phone.cleaner.junk.remover.storage.boost.ui.screens.battery.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.SectionTitle
import com.phone.cleaner.junk.remover.storage.boost.ui.common.tileCardSurface
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.battery.models.infoStats
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.BatteryUiState
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Green
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.GreenLight
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DAmberEnd
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DRoseEnd
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DVioletEnd
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.OrbBlue
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.OrbIndigo
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.OrbViolet
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor
import kotlin.math.cos
import kotlin.math.sin

private val ProgressRingSize = 236.dp
private val ProgressBatteryWidth = 96.dp
private val SuccessBatteryWidth = 88.dp
private val HeroShape = RoundedCornerShape(28.dp)
private const val RING_STROKE_DP = 10f
private const val RING_GLOW_DP = 18f
private const val RING_KNOB_DP = 7f
private const val SWEEP_START = -90f
private const val FULL_SWEEP = 360f

@Composable
internal fun BatteryOptimizingPhase(
    state: BatteryUiState,
    modifier: Modifier = Modifier,
) {
    val steps = state.selectedOrderedSteps
    val total = steps.size.coerceAtLeast(1)
    val activeStep = (state.finishedStepCount + 1).coerceAtMost(total)

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        Box(contentAlignment = Alignment.Center) {
            OptimizeProgressRing(
                progress = state.finishedStepCount / total.toFloat(),
                modifier = Modifier.size(ProgressRingSize),
            )
            Battery3D(
                level = state.level / 100f,
                liquidColors = batteryLiquidColors(state.level, state.isCharging),
                modifier = Modifier
                    .width(ProgressBatteryWidth)
                    .aspectRatio(BATTERY_ART_ASPECT),
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = stringResource(R.string.battery_optimizing),
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground,
            ),
        )
        Text(
            text = stringResource(R.string.battery_applying_progress, activeStep, total),
            modifier = Modifier.padding(top = 4.dp),
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
        )

        Spacer(modifier = Modifier.height(22.dp))

        BatteryStepProgressCard(steps = steps, statusOf = state::stepStatus)

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
internal fun BatteryCompletePhase(
    state: BatteryUiState,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SuccessHero(state = state)

        BatteryStepProgressCard(
            steps = state.selectedOrderedSteps,
            statusOf = state::stepStatus,
        )

        SectionTitle(title = stringResource(R.string.battery_information))

        BatteryStatGrid(items = state.infoStats())

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun SuccessHero(state: BatteryUiState) {
    val extendedColors = AppTheme.extendedColors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .tileCardSurface(HeroShape)
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Confetti(modifier = Modifier.size(width = 260.dp, height = 170.dp))
            Battery3D(
                level = 1f,
                liquidColors = listOf(GreenLight, Green),
                badge = Battery3DBadge.Check,
                modifier = Modifier
                    .width(SuccessBatteryWidth)
                    .aspectRatio(BATTERY_ART_ASPECT),
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.battery_successful),
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground,
            ),
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(R.string.battery_successful_desc),
            modifier = Modifier.padding(top = 6.dp),
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HeroChip(
                text = pluralStringResource(
                    R.plurals.battery_applied_count,
                    state.appliedStepCount,
                    state.appliedStepCount,
                ),
                background = extendedColors.softAccentGreen,
                content = extendedColors.onSoftAccentGreen,
                dot = extendedColors.accentGreen,
            )
            if (state.skippedStepCount > 0) {
                HeroChip(
                    text = pluralStringResource(
                        R.plurals.battery_skipped_count,
                        state.skippedStepCount,
                        state.skippedStepCount,
                    ),
                    background = extendedColors.softAccentOrange,
                    content = extendedColors.onSoftAccentOrange,
                    dot = extendedColors.accentOrange,
                )
            }
        }
    }
}

@Composable
private fun OptimizeProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
) {
    val extendedColors = AppTheme.extendedColors
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 600),
        label = "batteryOptimizeRing",
    )
    Canvas(modifier = modifier.graphicsLayer { scaleX = if (isRtl) -1f else 1f }) {
        val stroke = RING_STROKE_DP.dp.toPx()
        val radius = size.minDimension / 2f - RING_GLOW_DP.dp.toPx()
        val topLeft = Offset(center.x - radius, center.y - radius)
        val arcSize = Size(radius * 2f, radius * 2f)
        drawCircle(color = extendedColors.mutedBackground, radius = size.minDimension / 2f)
        drawCircle(color = extendedColors.pedestalShade, radius = radius, style = Stroke(width = stroke))
        if (animated <= 0f) return@Canvas
        val brush = Brush.linearGradient(
            colors = listOf(OrbBlue, OrbIndigo, OrbViolet),
            start = topLeft,
            end = Offset(topLeft.x + arcSize.width, topLeft.y + arcSize.height),
        )
        val sweep = FULL_SWEEP * animated
        drawArc(
            brush = brush,
            startAngle = SWEEP_START,
            sweepAngle = sweep,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            alpha = 0.16f,
            style = Stroke(width = RING_GLOW_DP.dp.toPx(), cap = StrokeCap.Round),
        )
        drawArc(
            brush = brush,
            startAngle = SWEEP_START,
            sweepAngle = sweep,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
        val end = Math.toRadians((SWEEP_START + sweep).toDouble())
        val knob = Offset(
            center.x + radius * cos(end).toFloat(),
            center.y + radius * sin(end).toFloat(),
        )
        drawCircle(color = Color.White, radius = RING_KNOB_DP.dp.toPx(), center = knob)
        drawCircle(
            color = OrbViolet,
            radius = RING_KNOB_DP.dp.toPx(),
            center = knob,
            style = Stroke(width = 3.dp.toPx()),
        )
    }
}

@Composable
private fun Confetti(modifier: Modifier = Modifier) {
    val pieces = listOf(
        Triple(Offset(0.05f, 0.12f), Icon3DAmberEnd, 20f),
        Triple(Offset(0.16f, 0.62f), AppMainColor, -30f),
        Triple(Offset(0.88f, 0.16f), Icon3DRoseEnd, 35f),
        Triple(Offset(0.95f, 0.7f), Icon3DVioletEnd, -15f),
        Triple(Offset(0.78f, 0.42f), Green, 50f),
        Triple(Offset(0.02f, 0.86f), Icon3DAmberEnd, 10f),
    )
    Canvas(modifier = modifier) {
        val pieceSize = Size(10.dp.toPx(), 5.dp.toPx())
        pieces.forEach { (fraction, color, angle) ->
            val topLeft = Offset(size.width * fraction.x, size.height * fraction.y)
            rotate(degrees = angle, pivot = Offset(topLeft.x + pieceSize.width / 2f, topLeft.y + pieceSize.height / 2f)) {
                drawRoundRect(
                    color = color,
                    topLeft = topLeft,
                    size = pieceSize,
                    cornerRadius = CornerRadius(pieceSize.height / 2f),
                )
            }
        }
    }
}
