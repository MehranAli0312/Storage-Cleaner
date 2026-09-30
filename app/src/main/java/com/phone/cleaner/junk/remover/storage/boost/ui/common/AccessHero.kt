package com.phone.cleaner.junk.remover.storage.boost.ui.common

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.ui.models.AccessHeroBadge
import com.phone.cleaner.junk.remover.storage.boost.ui.models.AccessHeroChip
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.components.pressTilt
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.components.drawSoftEllipse
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.components.sparklePath
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppSecondaryColor
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.ExtendedColors
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.White

private const val ART_WIDTH = 312f
private const val ART_HEIGHT = 256f
private const val MAIN_ICON_SIZE = 120f
private const val BADGE_SIZE = 52f
private const val BADGE_DEPTH = 5f
private const val BADGE_RING = 3f
private const val BADGE_GLYPH_SIZE = 24f
private const val FLOAT_DISTANCE_DP = 4f
private const val FLOAT_DURATION_MS = 2600

private val MainIconOrigin = Offset(96f, 70f)
private val BadgeOrigin = Offset(188f, 41f)
private const val START_CHIP_TOP = 38f
private const val END_CHIP_TOP = 152f

private val PrimaryGlowCenter = Offset(110f, 130f)
private val SecondaryGlowCenter = Offset(214f, 160f)
private val HaloCenter = Offset(156f, 132f)
private val RingCenter = Offset(156f, 128f)
private const val GLOW_RADIUS = 130f
private const val HALO_RADIUS = 118f
private const val OUTER_RING_RADIUS = 104f
private const val INNER_RING_RADIUS = 80f

private val PedestalTop = Rect(60f, 192f, 252f, 236f)
private val PedestalBottom = Rect(60f, 202f, 252f, 246f)
private val PedestalInner = Rect(90f, 200f, 222f, 228f)
private val ContactShadowCenter = Offset(156f, 244f)
private val IconShadowCenter = Offset(156f, 206f)

private val ChipShape = RoundedCornerShape(18.dp)
private val MaxArtWidth = 264.dp

private val pedestalSidePath = Path().apply {
    moveTo(PedestalTop.left, PedestalTop.center.y)
    lineTo(PedestalBottom.left, PedestalBottom.center.y)
    arcTo(PedestalBottom, 180f, -180f, false)
    lineTo(PedestalTop.right, PedestalTop.center.y)
    arcTo(PedestalTop, 0f, 180f, false)
    close()
}

private val pedestalRimBrush = Brush.horizontalGradient(
    colors = listOf(AppMainColor, AppSecondaryColor),
    startX = PedestalTop.left,
    endX = PedestalTop.right,
)

private val heroSparkles = listOf(
    sparklePath(Offset(48f, 73f), 9f) to AppMainColor.copy(alpha = 0.55f),
    sparklePath(Offset(270f, 145f), 7f) to AppSecondaryColor.copy(alpha = 0.6f),
    sparklePath(Offset(258f, 35f), 5f) to AppMainColor.copy(alpha = 0.45f),
)

@Composable
fun AccessHero(
    @DrawableRes mainIconRes: Int,
    mainPalette: Icon3DPalette,
    badge: AccessHeroBadge,
    startChip: AccessHeroChip,
    endChip: AccessHeroChip,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.extendedColors
    val floatOffset by rememberInfiniteTransition(label = "accessHeroFloat").animateFloat(
        initialValue = -FLOAT_DISTANCE_DP,
        targetValue = FLOAT_DISTANCE_DP,
        animationSpec = infiniteRepeatable(
            animation = tween(FLOAT_DURATION_MS, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "accessHeroFloatOffset",
    )

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        val artWidth = min(maxWidth, MaxArtWidth)
        val scale = artWidth.value / ART_WIDTH
        Box(
            modifier = Modifier
                .size(width = artWidth, height = (ART_HEIGHT * scale).dp)
                .pressTilt(),
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val unit = size.width / ART_WIDTH
                withTransform({ scale(scaleX = unit, scaleY = unit, pivot = Offset.Zero) }) {
                    drawBackdrop(colors)
                    drawPedestal(colors)
                }
            }
            Box(
                modifier = Modifier
                    .offset(x = (MainIconOrigin.x * scale).dp, y = (MainIconOrigin.y * scale).dp)
                    .graphicsLayer { translationY = floatOffset * density },
            ) {
                Icon3D(
                    iconRes = mainIconRes,
                    palette = mainPalette,
                    size = (MAIN_ICON_SIZE * scale).dp,
                )
            }
            HeroBadge(
                badge = badge,
                scale = scale,
                modifier = Modifier
                    .offset(x = (BadgeOrigin.x * scale).dp, y = (BadgeOrigin.y * scale).dp)
                    .graphicsLayer { translationY = floatOffset * density },
            )
        }
        HeroChip(
            chip = startChip,
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(y = (START_CHIP_TOP * scale).dp)
                .graphicsLayer { translationY = -floatOffset * density },
        )
        HeroChip(
            chip = endChip,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(y = (END_CHIP_TOP * scale).dp)
                .graphicsLayer { translationY = -floatOffset * density },
        )
    }
}

@Composable
private fun HeroBadge(badge: AccessHeroBadge, scale: Float, modifier: Modifier = Modifier) {
    val palette = badge.palette
    val badgeSize = (BADGE_SIZE * scale).dp
    Box(modifier = modifier.size(width = badgeSize, height = ((BADGE_SIZE + BADGE_DEPTH) * scale).dp)) {
        Box(
            modifier = Modifier
                .offset(y = (BADGE_DEPTH * scale).dp)
                .size(badgeSize)
                .clip(CircleShape)
                .background(palette.depth),
        )
        Box(
            modifier = Modifier
                .size(badgeSize)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(palette.start, palette.end)))
                .border((BADGE_RING * scale).dp, White, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(badge.iconRes),
                contentDescription = null,
                tint = White,
                modifier = Modifier.size((BADGE_GLYPH_SIZE * scale).dp),
            )
        }
    }
}

@Composable
private fun HeroChip(
    chip: AccessHeroChip,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.extendedColors
    Row(
        modifier = modifier
            .shadow(
                elevation = 14.dp,
                shape = ChipShape,
                ambientColor = colors.contactShadow,
                spotColor = colors.contactShadow,
            )
            .clip(ChipShape)
            .background(colors.glassSurface)
            .border(1.dp, colors.glassBorder, ChipShape)
            .padding(start = 6.dp, top = 6.dp, end = 14.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon3D(iconRes = chip.iconRes, palette = chip.palette, size = 24.dp)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = stringResource(chip.labelRes),
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
            ),
            maxLines = 1,
        )
    }
}

private fun DrawScope.drawBackdrop(colors: ExtendedColors) {
    drawGlow(PrimaryGlowCenter, GLOW_RADIUS, colors.glowPrimary)
    drawGlow(SecondaryGlowCenter, GLOW_RADIUS, colors.glowSecondary)
    drawGlow(HaloCenter, HALO_RADIUS, colors.glassSurface)
    drawCircle(
        color = AppMainColor.copy(alpha = 0.16f),
        radius = OUTER_RING_RADIUS,
        center = RingCenter,
        style = Stroke(
            width = 1.2f,
            cap = StrokeCap.Round,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(3f, 7f)),
        ),
    )
    drawCircle(
        color = AppSecondaryColor.copy(alpha = 0.14f),
        radius = INNER_RING_RADIUS,
        center = RingCenter,
        style = Stroke(width = 1f),
    )
    heroSparkles.forEach { (path, color) -> drawPath(path = path, color = color) }
    drawCircle(color = AppSecondaryColor.copy(alpha = 0.35f), radius = 4f, center = Offset(62f, 150f))
    drawCircle(color = AppMainColor.copy(alpha = 0.35f), radius = 3f, center = Offset(236f, 190f))
}

private fun DrawScope.drawPedestal(colors: ExtendedColors) {
    drawSoftEllipse(ContactShadowCenter, 108f, 12f, colors.contactShadow)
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
        brush = pedestalRimBrush,
        topLeft = PedestalTop.topLeft,
        size = PedestalTop.size,
        alpha = 0.55f,
        style = Stroke(width = 1.5f),
    )
    drawOval(
        color = AppMainColor.copy(alpha = 0.16f),
        topLeft = PedestalInner.topLeft,
        size = PedestalInner.size,
        style = Stroke(width = 1f),
    )
    drawSoftEllipse(IconShadowCenter, 66f, 10f, AppMainColor.copy(alpha = 0.3f))
}

private fun DrawScope.drawGlow(center: Offset, radius: Float, color: Color) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(color, color.copy(alpha = 0f)),
            center = center,
            radius = radius,
        ),
        radius = radius,
        center = center,
    )
}
