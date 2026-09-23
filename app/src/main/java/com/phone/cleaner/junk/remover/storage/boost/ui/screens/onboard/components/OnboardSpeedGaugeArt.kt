package com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppSecondaryColor
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.ExtendedColors
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.OrbIndigo
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.SoftAccentLight
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.White
import kotlin.math.cos
import kotlin.math.sin

private const val GAUGE_RADIUS = 92f
private const val GAUGE_START_DEGREES = 135f
private const val GAUGE_SWEEP_DEGREES = 270f
private const val GAUGE_PROGRESS_DEGREES = 200f
private const val GAUGE_ORB_RADIUS = 60f
private const val TRACK_DEPTH = 6f

private val gaugeKnob = run {
    val radians = Math.toRadians((GAUGE_START_DEGREES + GAUGE_PROGRESS_DEGREES).toDouble())
    Offset(
        x = ArtFocus.x + GAUGE_RADIUS * cos(radians).toFloat(),
        y = ArtFocus.y + GAUGE_RADIUS * sin(radians).toFloat(),
    )
}

private val boltPath = Path().apply {
    moveTo(164f, 108f)
    lineTo(134f, 146f)
    lineTo(153f, 146f)
    lineTo(148f, 174f)
    lineTo(178f, 134f)
    lineTo(158f, 134f)
    close()
}

private val boltBrush = Brush.verticalGradient(
    colors = listOf(White, SoftAccentLight),
    startY = 108f,
    endY = 174f,
)

private val progressBrush = Brush.linearGradient(
    colors = listOf(AppMainColor, AppSecondaryColor),
    start = Offset(80f, 210f),
    end = Offset(250f, 90f),
)

private val boltStroke = Stroke(width = 3f, join = StrokeJoin.Round)

private val gaugeSparkle = sparklePath(Offset(44f, 158f), 8f)

private fun DrawScope.drawGaugeArc(
    center: Offset,
    radius: Float,
    sweep: Float,
    brush: Brush,
    width: Float,
    startAngle: Float = GAUGE_START_DEGREES,
    alpha: Float = 1f,
) {
    drawArc(
        brush = brush,
        startAngle = startAngle,
        sweepAngle = sweep,
        useCenter = false,
        topLeft = center - Offset(radius, radius),
        size = Size(radius * 2f, radius * 2f),
        alpha = alpha,
        style = Stroke(width = width, cap = StrokeCap.Round),
    )
}

internal fun DrawScope.drawSpeedGaugeArt(colors: ExtendedColors) {
    drawSoftEllipse(ArtFocus, 150f, 150f, colors.glowPrimary)
    drawGaugeArc(
        center = ArtFocus + Offset(0f, TRACK_DEPTH),
        radius = GAUGE_RADIUS,
        sweep = GAUGE_SWEEP_DEGREES,
        brush = SolidColor(colors.pedestalEdge),
        width = 26f,
    )
    drawGaugeArc(
        center = ArtFocus,
        radius = GAUGE_RADIUS,
        sweep = GAUGE_SWEEP_DEGREES,
        brush = Brush.verticalGradient(
            colors = listOf(colors.pedestalHighlight, colors.pedestalShade),
            startY = ArtFocus.y - GAUGE_RADIUS,
            endY = ArtFocus.y + GAUGE_RADIUS,
        ),
        width = 24f,
    )
    drawGaugeArc(
        center = ArtFocus,
        radius = GAUGE_RADIUS,
        sweep = GAUGE_PROGRESS_DEGREES,
        brush = SolidColor(OrbIndigo),
        width = 30f,
        alpha = 0.25f,
    )
    drawGaugeArc(
        center = ArtFocus,
        radius = GAUGE_RADIUS,
        sweep = GAUGE_PROGRESS_DEGREES,
        brush = progressBrush,
        width = 18f,
    )
    drawGaugeArc(
        center = ArtFocus,
        radius = 84f,
        sweep = 94f,
        brush = SolidColor(White),
        width = 3f,
        startAngle = 137f,
        alpha = 0.45f,
    )
    drawSoftEllipse(gaugeKnob, 20f, 20f, AppSecondaryColor.copy(alpha = 0.45f))
    drawCircle(White, radius = 11f, center = gaugeKnob)
    drawCircle(AppSecondaryColor, radius = 5f, center = gaugeKnob)
    drawGlossySphere(ArtFocus, GAUGE_ORB_RADIUS)
    drawPath(boltPath, boltBrush)
    drawPath(boltPath, White, style = boltStroke)
    drawCircle(AppSecondaryColor.copy(alpha = 0.8f), radius = 9f, center = Offset(40f, 70f))
    drawCircle(AppMainColor.copy(alpha = 0.85f), radius = 13f, center = Offset(276f, 220f))
    drawCircle(AppMainColor.copy(alpha = 0.5f), radius = 5f, center = Offset(268f, 44f))
    drawPath(gaugeSparkle, AppSecondaryColor, alpha = 0.6f)
}
