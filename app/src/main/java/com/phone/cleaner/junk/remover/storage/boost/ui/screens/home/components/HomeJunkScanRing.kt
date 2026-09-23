package com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.Icon3D
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models.HomeJunkRingValue
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models.homeStyle
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Green
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.GreenLight
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.OrbBlue
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.OrbIndigo
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.OrbViolet
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import kotlin.math.cos
import kotlin.math.sin

private const val GAUGE_UNITS = 136f
private const val BEZEL_RADIUS_UNITS = 68f
private const val GROOVE_RADIUS_UNITS = 61f
private const val ARC_RADIUS_UNITS = 52f
private const val ARC_STROKE_UNITS = 12f
private const val GLOW_STROKE_UNITS = 19f
private const val KNOB_RADIUS_UNITS = 5.5f
private const val KNOB_STROKE_UNITS = 3f
private const val DASH_ON_UNITS = 3f
private const val DASH_OFF_UNITS = 7f
private const val SEGMENT_GAP_DEGREES = 12f
private const val MIN_SEGMENT_DEGREES = 14f
private const val SWEEP_START_DEGREES = -90f
private const val FULL_SWEEP_DEGREES = 360f
private const val GLOW_ALPHA = 0.16f
private const val PERCENT_MAX = 100f

private const val REVEAL_MILLIS = 700
private const val ATTENTION_PULSE_COUNT = 3
private const val ATTENTION_PULSE_MILLIS = 230
private const val ATTENTION_MIN_ALPHA = 0.25f
private const val ATTENTION_MAX_SCALE = 1.12f

private val DiscSize = 80.dp
private val DiscElevation = 8.dp
private val CenterIconSize = 38.dp

@Composable
fun HomeJunkScanRing(
    value: HomeJunkRingValue,
    modifier: Modifier = Modifier,
    size: Dp = 136.dp,
    attentionTrigger: Int = 0,
) {
    val extendedColors = AppTheme.extendedColors
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val scanFraction by animateFloatAsState(
        targetValue = if (value is HomeJunkRingValue.Scanning) {
            (value.progress / PERCENT_MAX).coerceIn(0f, 1f)
        } else {
            0f
        },
        label = "junkGaugeScan",
    )
    val revealFraction by animateFloatAsState(
        targetValue = if (value is HomeJunkRingValue.Result) 1f else 0f,
        animationSpec = tween(REVEAL_MILLIS, easing = FastOutSlowInEasing),
        label = "junkGaugeReveal",
    )

    val attention = remember { Animatable(0f) }
    LaunchedEffect(attentionTrigger) {
        if (attentionTrigger == 0) return@LaunchedEffect
        attention.snapTo(0f)
        repeat(ATTENTION_PULSE_COUNT) {
            attention.animateTo(1f, tween(ATTENTION_PULSE_MILLIS, easing = FastOutSlowInEasing))
            attention.animateTo(0f, tween(ATTENTION_PULSE_MILLIS, easing = FastOutSlowInEasing))
        }
    }

    val segmentColors = (value as? HomeJunkRingValue.Result)?.segments.orEmpty()
        .map { it.group.homeStyle.accent to it.bytes }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer { scaleX = if (isRtl) -1f else 1f },
        ) {
            val unit = this.size.minDimension / GAUGE_UNITS
            drawBezel(
                unit = unit,
                highlight = extendedColors.pedestalHighlight,
                shade = extendedColors.pedestalShade,
                edge = extendedColors.pedestalEdgeHighlight,
                groove = extendedColors.mutedBackground,
            )
            when (value) {
                HomeJunkRingValue.PermissionRequired -> drawDashedTrack(unit, extendedColors.pedestalEdge)
                is HomeJunkRingValue.Scanning -> drawScanArc(unit, scanFraction)
                is HomeJunkRingValue.Result -> if (value.isClean) {
                    drawCleanRing(unit, revealFraction)
                } else {
                    drawSegments(unit, segmentColors, revealFraction)
                }
            }
        }

        Box(
            modifier = Modifier
                .size(DiscSize)
                .shadow(
                    elevation = DiscElevation,
                    shape = CircleShape,
                    ambientColor = extendedColors.contactShadow,
                    spotColor = extendedColors.contactShadow,
                )
                .background(
                    brush = Brush.verticalGradient(
                        listOf(extendedColors.pedestalHighlight, MaterialTheme.colorScheme.secondaryContainer),
                    ),
                    shape = CircleShape,
                )
                .graphicsLayer {
                    val scale = 1f + (ATTENTION_MAX_SCALE - 1f) * attention.value
                    scaleX = scale
                    scaleY = scale
                    alpha = 1f - (1f - ATTENTION_MIN_ALPHA) * attention.value
                },
            contentAlignment = Alignment.Center,
        ) {
            GaugeCenter(value = value)
        }
    }
}

@Composable
private fun GaugeCenter(value: HomeJunkRingValue) {
    when (value) {
        HomeJunkRingValue.PermissionRequired -> Icon3D(
            iconRes = R.drawable.ic_hero_glyph_lock,
            palette = Icon3DPalette.Amber,
            size = CenterIconSize,
        )

        is HomeJunkRingValue.Scanning -> GaugeLabel(
            value = stringResource(R.string.junk_scan_percent, value.progress),
            caption = stringResource(R.string.scanning),
            valueSize = 22,
        )

        is HomeJunkRingValue.Result -> if (value.isClean) {
            Icon3D(
                iconRes = R.drawable.ic_hero_glyph_check,
                palette = Icon3DPalette.Mint,
                size = CenterIconSize,
            )
        } else {
            GaugeLabel(
                value = value.totalBytes.formatStorageSize(),
                caption = stringResource(R.string.home_hero_found_label),
                valueSize = 16,
            )
        }
    }
}

@Composable
private fun GaugeLabel(
    value: String,
    caption: String,
    valueSize: Int,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 6.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.titleSmall.copy(
                fontSize = valueSize.sp,
                lineHeight = (valueSize + 2).sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onBackground,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = caption,
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                lineHeight = 12.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun DrawScope.drawBezel(
    unit: Float,
    highlight: Color,
    shade: Color,
    edge: Color,
    groove: Color,
) {
    val bezelRadius = BEZEL_RADIUS_UNITS * unit
    drawCircle(
        brush = Brush.linearGradient(
            colors = listOf(highlight, shade),
            start = Offset(center.x - bezelRadius, center.y - bezelRadius),
            end = Offset(center.x + bezelRadius, center.y + bezelRadius),
        ),
        radius = bezelRadius,
    )
    drawCircle(color = edge, radius = bezelRadius, style = Stroke(width = unit))
    drawCircle(color = groove, radius = GROOVE_RADIUS_UNITS * unit)
    drawCircle(
        color = shade,
        radius = ARC_RADIUS_UNITS * unit,
        style = Stroke(width = ARC_STROKE_UNITS * unit),
    )
}

private fun DrawScope.drawDashedTrack(unit: Float, color: Color) {
    drawCircle(
        color = color,
        radius = ARC_RADIUS_UNITS * unit,
        style = Stroke(
            width = 2f * unit,
            cap = StrokeCap.Round,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(DASH_ON_UNITS * unit, DASH_OFF_UNITS * unit)),
        ),
    )
}

private fun DrawScope.drawScanArc(unit: Float, fraction: Float) {
    if (fraction <= 0f) return
    val brush = Brush.linearGradient(
        colors = listOf(OrbBlue, OrbIndigo, OrbViolet),
        start = Offset(center.x - ARC_RADIUS_UNITS * unit, center.y - ARC_RADIUS_UNITS * unit),
        end = Offset(center.x + ARC_RADIUS_UNITS * unit, center.y + ARC_RADIUS_UNITS * unit),
    )
    val sweep = FULL_SWEEP_DEGREES * fraction
    drawGlowArc(unit, brush, SWEEP_START_DEGREES, sweep)
    val endRadians = Math.toRadians((SWEEP_START_DEGREES + sweep).toDouble())
    val knob = Offset(
        x = center.x + ARC_RADIUS_UNITS * unit * cos(endRadians).toFloat(),
        y = center.y + ARC_RADIUS_UNITS * unit * sin(endRadians).toFloat(),
    )
    drawCircle(color = Color.White, radius = KNOB_RADIUS_UNITS * unit, center = knob)
    drawCircle(
        color = OrbViolet,
        radius = KNOB_RADIUS_UNITS * unit,
        center = knob,
        style = Stroke(width = KNOB_STROKE_UNITS * unit),
    )
}

private fun DrawScope.drawSegments(
    unit: Float,
    segments: List<Pair<Color, Long>>,
    reveal: Float,
) {
    val total = segments.sumOf { it.second }.toFloat()
    if (total <= 0f || reveal <= 0f) return
    val available = FULL_SWEEP_DEGREES - SEGMENT_GAP_DEGREES * segments.size
    val flexible = available - MIN_SEGMENT_DEGREES * segments.size
    var start = SWEEP_START_DEGREES
    segments.forEach { (color, bytes) ->
        val span = MIN_SEGMENT_DEGREES + flexible * bytes / total
        drawGlowArc(unit, Brush.linearGradient(listOf(color, color)), start, span * reveal)
        start += span + SEGMENT_GAP_DEGREES
    }
}

private fun DrawScope.drawCleanRing(unit: Float, reveal: Float) {
    if (reveal <= 0f) return
    val brush = Brush.linearGradient(
        colors = listOf(GreenLight, Green),
        start = Offset(center.x - ARC_RADIUS_UNITS * unit, center.y - ARC_RADIUS_UNITS * unit),
        end = Offset(center.x + ARC_RADIUS_UNITS * unit, center.y + ARC_RADIUS_UNITS * unit),
    )
    drawGlowArc(unit, brush, SWEEP_START_DEGREES, FULL_SWEEP_DEGREES * reveal)
}

private fun DrawScope.drawGlowArc(
    unit: Float,
    brush: Brush,
    startAngle: Float,
    sweepAngle: Float,
) {
    val radius = ARC_RADIUS_UNITS * unit
    val topLeft = Offset(center.x - radius, center.y - radius)
    val arcSize = Size(radius * 2f, radius * 2f)
    drawArc(
        brush = brush,
        startAngle = startAngle,
        sweepAngle = sweepAngle,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        alpha = GLOW_ALPHA,
        style = Stroke(width = GLOW_STROKE_UNITS * unit, cap = StrokeCap.Round),
    )
    drawArc(
        brush = brush,
        startAngle = startAngle,
        sweepAngle = sweepAngle,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = ARC_STROKE_UNITS * unit, cap = StrokeCap.Round),
    )
}
