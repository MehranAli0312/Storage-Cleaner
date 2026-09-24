package com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo
import com.phone.cleaner.junk.remover.storage.boost.ui.common.FloatingIcon3D
import com.phone.cleaner.junk.remover.storage.boost.ui.common.GradientHeroSurface
import com.phone.cleaner.junk.remover.storage.boost.ui.common.HERO_SECONDARY_ALPHA
import com.phone.cleaner.junk.remover.storage.boost.ui.common.appicon.AppIcon
import com.phone.cleaner.junk.remover.storage.boost.ui.common.heroTextStyle
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.components.pressTilt
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.BrandGradient
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.GreenLight
import java.text.NumberFormat

private val StageHeight = 176.dp
private val OrbitCenterY = 92.dp
private val OuterOrbitRadiusY = 46.dp
private val InnerOrbitRadiusY = 32.dp
private val GlowRadius = 92.dp
private val PillShape = CircleShape
private const val OUTER_ORBIT_WIDTH_FRACTION = 0.4f
private const val INNER_ORBIT_WIDTH_FRACTION = 0.3f
private const val OUTER_ORBIT_ALPHA = 0.22f
private const val INNER_ORBIT_ALPHA = 0.3f
private const val GLOW_ALPHA = 0.38f
private const val PILL_ALPHA = 0.2f
private const val BUBBLE_ICON_FRACTION = 0.62f

private val OrbitSlots: List<Pair<BiasAlignment, Dp>> = listOf(
    BiasAlignment(-0.76f, 0.2f) to 34.dp,
    BiasAlignment(-0.44f, 0.62f) to 30.dp,
    BiasAlignment(0.49f, 0.62f) to 30.dp,
    BiasAlignment(0.77f, 0.1f) to 34.dp,
    BiasAlignment(0.41f, -0.5f) to 24.dp,
)

@Composable
internal fun ProcessStartHero(
    apps: List<AppInfo>,
    modifier: Modifier = Modifier,
) {
    GradientHeroSurface(
        gradient = BrandGradient.colors,
        modifier = modifier.pressTilt(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            OrbitStage(apps = apps)
            Text(
                text = stringResource(R.string.automatic_mode),
                modifier = Modifier.padding(horizontal = 16.dp),
                style = heroTextStyle(fontSize = 20.sp, fontWeight = FontWeight.ExtraBold),
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.automatic_mode_detail),
                modifier = Modifier.padding(top = 6.dp, start = 24.dp, end = 24.dp),
                style = heroTextStyle(
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Normal,
                    alpha = HERO_SECONDARY_ALPHA,
                ),
                textAlign = TextAlign.Center,
            )
        }
        SelectedAppsPill(
            count = apps.size,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp),
        )
    }
}

@Composable
private fun OrbitStage(apps: List<AppInfo>) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(StageHeight),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) { drawOrbits() }
        apps.take(OrbitSlots.size).forEachIndexed { index, app ->
            val (alignment, size) = OrbitSlots[index]
            OrbitAppBubble(
                packageName = app.packageName,
                size = size,
                modifier = Modifier.align(alignment),
            )
        }
        FloatingIcon3D(
            iconRes = R.drawable.ic_tool_glyph_hibernate_apps,
            palette = Icon3DPalette.Indigo,
            iconSize = 96.dp,
            boxSize = 136.dp,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 20.dp),
        )
    }
}

private fun DrawScope.drawOrbits() {
    val center = Offset(size.width / 2f, OrbitCenterY.toPx())
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = GLOW_ALPHA), Color.Transparent),
            center = center,
            radius = GlowRadius.toPx(),
        ),
        radius = GlowRadius.toPx(),
        center = center,
    )
    drawOrbit(
        center = center,
        radiusX = size.width * OUTER_ORBIT_WIDTH_FRACTION,
        radiusY = OuterOrbitRadiusY.toPx(),
        alpha = OUTER_ORBIT_ALPHA,
        pathEffect = null,
    )
    drawOrbit(
        center = center,
        radiusX = size.width * INNER_ORBIT_WIDTH_FRACTION,
        radiusY = InnerOrbitRadiusY.toPx(),
        alpha = INNER_ORBIT_ALPHA,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 6.dp.toPx())),
    )
}

private fun DrawScope.drawOrbit(
    center: Offset,
    radiusX: Float,
    radiusY: Float,
    alpha: Float,
    pathEffect: PathEffect?,
) {
    drawOval(
        color = Color.White.copy(alpha = alpha),
        topLeft = Offset(center.x - radiusX, center.y - radiusY),
        size = Size(radiusX * 2f, radiusY * 2f),
        style = Stroke(width = 1.5.dp.toPx(), pathEffect = pathEffect),
    )
}

@Composable
private fun OrbitAppBubble(
    packageName: String,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(size)
            .shadow(elevation = 6.dp, shape = CircleShape)
            .clip(CircleShape)
            .background(Color.White),
        contentAlignment = Alignment.Center,
    ) {
        AppIcon(
            packageName = packageName,
            contentDescription = null,
            modifier = Modifier.size(size * BUBBLE_ICON_FRACTION),
        )
    }
}

@Composable
private fun SelectedAppsPill(count: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(PillShape)
            .background(Color.White.copy(alpha = PILL_ALPHA))
            .padding(start = 10.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(GreenLight),
        )
        Text(
            text = pluralStringResource(
                R.plurals.am_apps_selected,
                count,
                NumberFormat.getIntegerInstance().format(count),
            ),
            modifier = Modifier.padding(start = 6.dp),
            style = heroTextStyle(fontSize = 12.sp, fontWeight = FontWeight.Bold),
            maxLines = 1,
        )
    }
}
