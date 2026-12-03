package com.phone.cleaner.junk.remover.storage.boost.ui.common

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DGlyphFit
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.components.pressTilt
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme

private val StageHeight = 148.dp
private val IconBoxSize = 136.dp
private val IconSize = 96.dp
private val BadgeSize = 30.dp
private val BadgeRing = 3.dp
private val BadgeGlyphSize = 14.dp
private val GlowRadius = 96.dp
private val ShadowRadiusX = 52.dp
private val ShadowRadiusY = 8.dp
private val ShadowCenterY = 134.dp
private const val SHADOW_ALPHA = 0.28f

@Composable
fun StatusHero(
    @DrawableRes iconRes: Int,
    @DrawableRes badgeIconRes: Int,
    badgeBrush: Brush,
    modifier: Modifier = Modifier,
    palette: Icon3DPalette = Icon3DPalette.Sky,
    glyphFit: Icon3DGlyphFit = Icon3DGlyphFit.Centered,
) {
    val glowColor = AppTheme.extendedColors.glowPrimary
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(StageHeight),
        contentAlignment = Alignment.TopCenter,
    ) {
        Canvas(modifier = Modifier.matchParentSize()) { drawStage(glowColor) }
        Box(modifier = Modifier.size(IconBoxSize).pressTilt()) {
            FloatingIcon3D(
                iconRes = iconRes,
                palette = palette,
                iconSize = IconSize,
                boxSize = IconBoxSize,
                glyphFit = glyphFit,
                sparkleTint = AppMainColor,
            )
            StatusBadge(
                iconRes = badgeIconRes,
                brush = badgeBrush,
                modifier = Modifier.align(Alignment.TopEnd),
            )
        }
    }
}

@Composable
private fun StatusBadge(
    @DrawableRes iconRes: Int,
    brush: Brush,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(BadgeSize)
            .clip(CircleShape)
            .background(brush = brush, shape = CircleShape)
            .border(BadgeRing, Color.White, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(BadgeGlyphSize),
        )
    }
}

private fun DrawScope.drawStage(glowColor: Color) {
    val glowCenter = Offset(size.width / 2f, IconBoxSize.toPx() / 2f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(glowColor, Color.Transparent),
            center = glowCenter,
            radius = GlowRadius.toPx(),
        ),
        radius = GlowRadius.toPx(),
        center = glowCenter,
    )
    drawSoftEllipse(
        center = Offset(size.width / 2f, ShadowCenterY.toPx()),
        radiusX = ShadowRadiusX.toPx(),
        radiusY = ShadowRadiusY.toPx(),
        color = AppMainColor.copy(alpha = SHADOW_ALPHA),
    )
}

private fun DrawScope.drawSoftEllipse(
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
