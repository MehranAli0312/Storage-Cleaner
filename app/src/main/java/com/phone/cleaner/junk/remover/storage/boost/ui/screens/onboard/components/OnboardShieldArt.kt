package com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppSecondaryColor
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.ExtendedColors
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.OrbRimGlow
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.OrbViolet
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.ShieldBlue
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.ShieldCheckShadow
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.ShieldDepthEnd
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.ShieldDepthStart
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.ShieldIndigo
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.ShieldSky
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.White

private const val SHIELD_DEPTH = 10f
private const val CHECK_SHADOW_OFFSET = 2f

private val shieldOutline = Path().apply {
    moveTo(156f, 44f)
    cubicTo(184f, 60f, 214f, 68f, 240f, 70f)
    lineTo(240f, 138f)
    cubicTo(240f, 188f, 204f, 220f, 156f, 236f)
    cubicTo(108f, 220f, 72f, 188f, 72f, 138f)
    lineTo(72f, 70f)
    cubicTo(98f, 68f, 128f, 60f, 156f, 44f)
    close()
}

private val shieldInset = Path().apply {
    moveTo(156f, 64f)
    cubicTo(179f, 77f, 203f, 84f, 224f, 86f)
    lineTo(224f, 140f)
    cubicTo(224f, 179f, 195f, 205f, 156f, 218f)
    cubicTo(117f, 205f, 88f, 179f, 88f, 140f)
    lineTo(88f, 86f)
    cubicTo(109f, 84f, 133f, 77f, 156f, 64f)
    close()
}

private val shieldGloss = Path().apply {
    moveTo(156f, 46f)
    cubicTo(128f, 62f, 98f, 70f, 74f, 72f)
    lineTo(74f, 120f)
    cubicTo(110f, 110f, 136f, 92f, 156f, 46f)
    close()
}

private val checkPath = Path().apply {
    moveTo(122f, 140f)
    lineTo(147f, 164f)
    lineTo(194f, 116f)
}

private val ShieldGradientStart = Offset(84f, 50f)
private val ShieldGradientEnd = Offset(232f, 236f)

private val shieldFaceBrush = Brush.linearGradient(
    0f to ShieldSky,
    0.45f to ShieldBlue,
    0.8f to ShieldIndigo,
    1f to OrbViolet,
    start = ShieldGradientStart,
    end = ShieldGradientEnd,
)

private val shieldDepthBrush = Brush.linearGradient(
    colors = listOf(ShieldDepthStart, ShieldDepthEnd),
    start = ShieldGradientStart,
    end = ShieldGradientEnd,
)

private val shieldEdgeBrush = Brush.linearGradient(
    0f to White.copy(alpha = 0.95f),
    0.5f to White.copy(alpha = 0.1f),
    1f to OrbRimGlow.copy(alpha = 0.8f),
    start = ShieldGradientStart,
    end = ShieldGradientEnd,
)

private val shieldInsetBrush = Brush.verticalGradient(
    colors = listOf(White.copy(alpha = 0.35f), White.copy(alpha = 0.04f)),
    startY = 64f,
    endY = 218f,
)

private val shieldGlossBrush = Brush.linearGradient(
    colors = listOf(White.copy(alpha = 0.55f), White.copy(alpha = 0f)),
    start = Offset(100f, 60f),
    end = Offset(160f, 150f),
)

private val checkStroke = Stroke(width = 15f, cap = StrokeCap.Round, join = StrokeJoin.Round)
private val edgeStroke = Stroke(width = 3f)
private val insetStroke = Stroke(width = 1.5f)

private val shieldSparkle = sparklePath(Offset(258f, 158f), 8f)

internal fun DrawScope.drawShieldArt(colors: ExtendedColors) {
    drawSoftEllipse(ArtFocus, 150f, 150f, colors.glowPrimary)
    drawOrbitHalf(front = false)
    translate(top = SHIELD_DEPTH) {
        drawPath(shieldOutline, shieldDepthBrush)
    }
    drawPath(shieldOutline, shieldFaceBrush)
    drawPath(shieldOutline, shieldEdgeBrush, style = edgeStroke)
    drawPath(shieldInset, shieldInsetBrush)
    drawPath(shieldInset, White.copy(alpha = 0.35f), style = insetStroke)
    drawPath(shieldGloss, shieldGlossBrush)
    translate(top = CHECK_SHADOW_OFFSET) {
        drawPath(checkPath, ShieldCheckShadow.copy(alpha = 0.3f), style = checkStroke)
    }
    drawPath(checkPath, White, style = checkStroke)
    drawOrbitHalf(front = true)
    drawCircle(AppMainColor, radius = 5f, center = OrbitStartPoint)
    drawCircle(AppSecondaryColor.copy(alpha = 0.8f), radius = 10f, center = Offset(40f, 66f))
    drawCircle(AppMainColor.copy(alpha = 0.85f), radius = 13f, center = Offset(276f, 210f))
    drawCircle(AppMainColor.copy(alpha = 0.5f), radius = 5f, center = Offset(264f, 40f))
    drawPath(shieldSparkle, AppSecondaryColor, alpha = 0.6f)
}
