package com.phone.cleaner.junk.remover.storage.boost.ui.screens.battery.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Green
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.GreenLight
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DAmberEnd
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DAmberStart
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DRoseStart
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Red
import kotlin.math.PI
import kotlin.math.sin

private const val ART_WIDTH_UNITS = 94f
private const val SHELL_WIDTH = 86f
private const val SHELL_HEIGHT = 150f
private const val SHELL_TOP = 9f
private const val SHELL_CORNER = 26f
private const val DEPTH_OFFSET_X = 4f
private const val DEPTH_OFFSET_Y = 6f
private const val WELL_INSET = 9f
private const val WELL_CORNER = 18f
private const val CAP_WIDTH = 24f
private const val CAP_HEIGHT = 14f
private const val WAVE_AMPLITUDE = 3f
private const val WAVE_STEP = 2f
private const val WAVE_CYCLE_MILLIS = 2200
private const val LOW_LEVEL = 20
private const val MEDIUM_LEVEL = 50
const val BATTERY_ART_ASPECT = ART_WIDTH_UNITS / 176f

enum class Battery3DBadge { None, Bolt, Check }

fun batteryLiquidColors(level: Int, isCharging: Boolean): List<Color> = when {
    isCharging || level > MEDIUM_LEVEL -> listOf(GreenLight, Green)
    level > LOW_LEVEL -> listOf(Icon3DAmberStart, Icon3DAmberEnd)
    else -> listOf(Icon3DRoseStart, Red)
}

@Composable
fun Battery3D(
    level: Float,
    liquidColors: List<Color>,
    modifier: Modifier = Modifier,
    badge: Battery3DBadge = Battery3DBadge.None,
) {
    val extendedColors = AppTheme.extendedColors
    val fill by animateFloatAsState(
        targetValue = level.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 900),
        label = "batteryLiquid",
    )
    val wavePhase by rememberInfiniteTransition(label = "batteryWave").animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(WAVE_CYCLE_MILLIS, easing = LinearEasing)),
        label = "batteryWavePhase",
    )

    Canvas(modifier = modifier) {
        val unit = size.width / ART_WIDTH_UNITS
        drawShell(
            unit = unit,
            highlight = extendedColors.pedestalHighlight,
            shade = extendedColors.pedestalShade,
            edge = extendedColors.pedestalEdge,
            edgeHighlight = extendedColors.pedestalEdgeHighlight,
            well = extendedColors.mutedBackground,
            shadow = extendedColors.contactShadow,
        )
        drawLiquid(unit = unit, fill = fill, phase = wavePhase, colors = liquidColors)
        drawGloss(unit)
        when (badge) {
            Battery3DBadge.Bolt -> drawBolt(unit, liquidColors.last())
            Battery3DBadge.Check -> drawCheck(unit, liquidColors.last())
            Battery3DBadge.None -> Unit
        }
    }
}

private fun DrawScope.drawShell(
    unit: Float,
    highlight: Color,
    shade: Color,
    edge: Color,
    edgeHighlight: Color,
    well: Color,
    shadow: Color,
) {
    drawOval(
        color = shadow,
        topLeft = Offset(4f * unit, 164f * unit),
        size = Size(86f * unit, 12f * unit),
        alpha = 0.5f,
    )
    val capLeft = (SHELL_WIDTH / 2f - CAP_WIDTH / 2f) * unit
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(edgeHighlight, edge), startY = 0f, endY = CAP_HEIGHT * unit),
        topLeft = Offset(capLeft, 0f),
        size = Size(CAP_WIDTH * unit, CAP_HEIGHT * unit),
        cornerRadius = CornerRadius(5f * unit),
    )
    val corner = CornerRadius(SHELL_CORNER * unit)
    val shellSize = Size(SHELL_WIDTH * unit, SHELL_HEIGHT * unit)
    drawRoundRect(
        color = edge,
        topLeft = Offset(DEPTH_OFFSET_X * unit, (SHELL_TOP + DEPTH_OFFSET_Y) * unit),
        size = shellSize,
        cornerRadius = corner,
    )
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(highlight, shade),
            start = Offset(0f, SHELL_TOP * unit),
            end = Offset(SHELL_WIDTH * unit, (SHELL_TOP + SHELL_HEIGHT) * unit),
        ),
        topLeft = Offset(0f, SHELL_TOP * unit),
        size = shellSize,
        cornerRadius = corner,
    )
    drawRoundRect(
        color = edgeHighlight,
        topLeft = Offset(0f, SHELL_TOP * unit),
        size = shellSize,
        cornerRadius = corner,
        style = Stroke(width = 1.5f * unit),
    )
    drawRoundRect(
        color = well,
        topLeft = Offset(WELL_INSET * unit, (SHELL_TOP + WELL_INSET) * unit),
        size = wellSize(unit),
        cornerRadius = CornerRadius(WELL_CORNER * unit),
    )
}

private fun wellSize(unit: Float) = Size(
    (SHELL_WIDTH - WELL_INSET * 2f) * unit,
    (SHELL_HEIGHT - WELL_INSET * 2f) * unit,
)

private fun DrawScope.drawLiquid(
    unit: Float,
    fill: Float,
    phase: Float,
    colors: List<Color>,
) {
    if (fill <= 0f) return
    val left = WELL_INSET * unit
    val top = (SHELL_TOP + WELL_INSET) * unit
    val well = wellSize(unit)
    val bottom = top + well.height
    val surface = bottom - well.height * fill
    val clip = Path().apply {
        addRoundRect(RoundRect(left, top, left + well.width, bottom, CornerRadius(WELL_CORNER * unit)))
    }
    val points = generateSequence(0f) { it + WAVE_STEP * unit }
        .takeWhile { it <= well.width }
        .map { x -> Offset(left + x, surface + WAVE_AMPLITUDE * unit * sin(phase + x / (well.width / 2f) * PI.toFloat())) }
        .toList()
    val waveTop = Path().apply {
        points.forEachIndexed { index, point -> if (index == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y) }
    }
    val body = Path().apply {
        points.forEachIndexed { index, point -> if (index == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y) }
        lineTo(left + well.width, bottom)
        lineTo(left, bottom)
        close()
    }
    clipPath(clip) {
        drawPath(
            path = body,
            brush = Brush.verticalGradient(colors, startY = surface, endY = bottom),
        )
        drawPath(
            path = waveTop,
            color = Color.White.copy(alpha = 0.55f),
            style = Stroke(width = 2f * unit, cap = StrokeCap.Round),
        )
        val bubbleSpan = bottom - surface
        listOf(0.3f to 0.45f, 0.62f to 0.7f, 0.45f to 0.25f).forEachIndexed { index, (fx, fy) ->
            drawCircle(
                color = Color.White.copy(alpha = 0.35f),
                radius = (3f - index) * unit,
                center = Offset(left + well.width * fx, surface + bubbleSpan * fy),
            )
        }
    }
}

private fun DrawScope.drawGloss(unit: Float) {
    val top = (SHELL_TOP + WELL_INSET + 6f) * unit
    val height = (SHELL_HEIGHT - WELL_INSET * 2f - 12f) * unit
    drawRoundRect(
        brush = Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.6f), Color.White.copy(alpha = 0.08f)),
            startY = top,
            endY = top + height,
        ),
        topLeft = Offset((WELL_INSET + 5f) * unit, top),
        size = Size(13.6f * unit, height),
        cornerRadius = CornerRadius(8f * unit),
    )
}

private fun DrawScope.drawBolt(unit: Float, accent: Color) {
    val cx = SHELL_WIDTH / 2f * unit
    val cy = (SHELL_TOP + SHELL_HEIGHT / 2f) * unit
    val bolt = Path().apply {
        moveTo(cx + 5f * unit, cy - 22f * unit)
        lineTo(cx - 13f * unit, cy + 3f * unit)
        lineTo(cx - 1f * unit, cy + 3f * unit)
        lineTo(cx - 5f * unit, cy + 22f * unit)
        lineTo(cx + 13f * unit, cy - 3f * unit)
        lineTo(cx + 1f * unit, cy - 3f * unit)
        close()
    }
    drawPath(bolt, color = Color.White)
    drawPath(bolt, color = accent, style = Stroke(width = 2f * unit, join = StrokeJoin.Round))
}

private fun DrawScope.drawCheck(unit: Float, accent: Color) {
    val center = Offset(SHELL_WIDTH / 2f * unit, (SHELL_TOP + SHELL_HEIGHT / 2f) * unit)
    drawCircle(color = Color.White, radius = 18f * unit, center = center)
    val check = Path().apply {
        moveTo(center.x - 8f * unit, center.y)
        lineTo(center.x - 2.5f * unit, center.y + 5.5f * unit)
        lineTo(center.x + 8.5f * unit, center.y - 5.5f * unit)
    }
    drawPath(
        check,
        color = accent,
        style = Stroke(width = 3.6f * unit, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
}
