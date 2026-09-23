package com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppSecondaryColor
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.ExtendedColors
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.OrbBlue
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.OrbHighlight
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.OrbIndigo
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.OrbRimGlow
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.OrbViolet
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.White

internal const val ART_WIDTH = 312f
internal const val ART_HEIGHT = 320f

internal val ArtFocus = Offset(156f, 140f)
internal val OrbitStartPoint = Offset(18f, 176f)
internal val OrbitEndPoint = Offset(292f, 118f)

private val OrbitCenter = Offset(155f, 147f)
private val OrbitSize = Size(280f, 76f)
private const val ORBIT_TILT_DEGREES = -12f
private const val ORBIT_BACK_ALPHA = 0.45f
private const val ORBIT_STROKE = 3f

private val PedestalTop = Rect(38f, 234f, 274f, 290f)
private val PedestalBottom = Rect(38f, 254f, 274f, 310f)
private val PedestalInner = Rect(72f, 244f, 240f, 280f)
private val PedestalGlowCenter = Offset(156f, 266f)
private val ContactShadowCenter = Offset(156f, 258f)

private val pedestalSidePath = Path().apply {
    moveTo(PedestalTop.left, PedestalTop.center.y)
    lineTo(PedestalBottom.left, PedestalBottom.center.y)
    arcTo(PedestalBottom, 180f, -180f, false)
    lineTo(PedestalTop.right, PedestalTop.center.y)
    arcTo(PedestalTop, 0f, 180f, false)
    close()
}

internal val brandLineBrush = Brush.horizontalGradient(
    colors = listOf(AppMainColor, AppSecondaryColor),
    startX = OrbitCenter.x - OrbitSize.width / 2f,
    endX = OrbitCenter.x + OrbitSize.width / 2f,
)

internal fun DrawScope.drawSoftEllipse(
    center: Offset,
    radiusX: Float,
    radiusY: Float,
    color: Color,
) {
    withTransform({ scale(scaleX = 1f, scaleY = radiusY / radiusX, pivot = center) }) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(color, color.copy(alpha = 0f)),
                center = center,
                radius = radiusX,
            ),
            radius = radiusX,
            center = center,
        )
    }
}

internal fun DrawScope.drawPedestal(colors: ExtendedColors) {
    drawSoftEllipse(PedestalGlowCenter, 150f, 56f, colors.glowPrimary)
    drawPath(
        path = pedestalSidePath,
        brush = Brush.horizontalGradient(
            colors = listOf(colors.pedestalEdge, colors.pedestalEdgeHighlight, colors.pedestalEdge),
            startX = PedestalTop.left,
            endX = PedestalTop.right,
        ),
    )
    drawOval(
        brush = Brush.verticalGradient(
            colors = listOf(colors.pedestalHighlight, colors.pedestalShade),
            startY = PedestalTop.top,
            endY = PedestalTop.bottom,
        ),
        topLeft = PedestalTop.topLeft,
        size = PedestalTop.size,
    )
    drawOval(
        brush = brandLineBrush,
        topLeft = PedestalTop.topLeft + Offset(1f, 1f),
        size = Size(PedestalTop.width - 2f, PedestalTop.height - 2f),
        alpha = 0.8f,
        style = Stroke(width = 2f),
    )
    drawOval(
        color = AppMainColor.copy(alpha = 0.2f),
        topLeft = PedestalInner.topLeft,
        size = PedestalInner.size,
        style = Stroke(width = 1.5f),
    )
    drawSoftEllipse(ContactShadowCenter, 86f, 18f, colors.contactShadow)
}

internal fun DrawScope.drawOrbitHalf(front: Boolean) {
    rotate(ORBIT_TILT_DEGREES, OrbitCenter) {
        drawArc(
            brush = brandLineBrush,
            startAngle = if (front) 0f else 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = OrbitCenter - Offset(OrbitSize.width / 2f, OrbitSize.height / 2f),
            size = OrbitSize,
            alpha = if (front) 1f else ORBIT_BACK_ALPHA,
            style = Stroke(width = ORBIT_STROKE, cap = StrokeCap.Round),
        )
    }
}

internal fun DrawScope.drawGlossySphere(
    center: Offset,
    radius: Float,
    glow: Color? = null,
) {
    if (glow != null) {
        drawSoftEllipse(center, radius * 1.6f, radius * 1.6f, glow)
    }
    drawCircle(
        brush = Brush.radialGradient(
            0f to OrbHighlight,
            0.3f to OrbBlue,
            0.68f to OrbIndigo,
            1f to OrbViolet,
            center = Offset(center.x - radius * 0.39f, center.y - radius * 0.45f),
            radius = radius * 1.7f,
        ),
        radius = radius,
        center = center,
    )
    drawCircle(
        brush = Brush.linearGradient(
            0f to White.copy(alpha = 0.9f),
            0.5f to White.copy(alpha = 0f),
            1f to OrbRimGlow.copy(alpha = 0.8f),
            start = center - Offset(radius * 0.86f, radius * 0.9f),
            end = center + Offset(radius * 0.86f, radius * 0.9f),
        ),
        radius = radius - 1f,
        center = center,
        style = Stroke(width = 2f),
    )
    val specular = Offset(center.x - radius * 0.39f, center.y - radius * 0.545f)
    rotate(-30f, specular) {
        drawSoftEllipse(specular, radius * 0.45f, radius * 0.25f, White.copy(alpha = 0.95f))
    }
}

internal fun DrawScope.drawMiniOrb(
    center: Offset,
    radius: Float,
    highlight: Color,
    base: Color,
) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(highlight, base),
            center = center - Offset(radius * 0.3f, radius * 0.3f),
            radius = radius * 1.3f,
        ),
        radius = radius,
        center = center,
    )
}

internal fun sparklePath(center: Offset, radius: Float): Path = Path().apply {
    val near = radius * 0.092f
    val far = radius * 0.316f
    val mid = radius * 0.237f
    val low = radius * 0.158f
    val x = center.x
    val y = center.y
    moveTo(x, y - radius)
    cubicTo(x + near, y - far, x + mid, y - low, x + radius, y)
    cubicTo(x + mid, y + low, x + near, y + far, x, y + radius)
    cubicTo(x - near, y + far, x - mid, y + low, x - radius, y)
    cubicTo(x - mid, y - low, x - near, y - far, x, y - radius)
    close()
}
