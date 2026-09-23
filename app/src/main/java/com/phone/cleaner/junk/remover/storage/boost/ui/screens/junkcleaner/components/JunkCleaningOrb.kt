package com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.Icon3D
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.models.JunkCleaningStep
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DSkyStart
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DVioletEnd
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import java.text.NumberFormat
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val OrbSize = 260.dp
private val DiscSize = 150.dp
private val OrbitRadius = 128.dp
private val OrbitTileSize = 30.dp
private val ChipShape = RoundedCornerShape(11.dp)
private const val START_ANGLE = -90f
private const val FULL_SWEEP = 360f
private const val ORBIT_DURATION_MS = 14000
private const val COMET_DURATION_MS = 1600
private const val COMET_SWEEP = 42f
private const val GLOW_ALPHA = 0.10f
private const val COMET_ALPHA = 0.55f
private const val CHIP_ALPHA = 0.12f
private const val DEGREES_TO_RADIANS = (Math.PI / 180.0).toFloat()

private val OrbitGlyphs = listOf(
    JunkCleaningStep.FILES.glyphRes to Icon3DPalette.Amber,
    JunkCleaningStep.APP_CACHE.glyphRes to Icon3DPalette.Sky,
    R.drawable.ic_wa_glyph_image to Icon3DPalette.Rose,
    R.drawable.ic_junk_glyph_folder to Icon3DPalette.Indigo,
)

@Composable
internal fun JunkCleaningOrb(
    progress: Float,
    bytes: Long,
    isFinished: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.extendedColors
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "orbProgress",
    )
    val motion = rememberInfiniteTransition(label = "orbMotion")
    val orbitAngle by motion.animateFloat(
        initialValue = 0f,
        targetValue = FULL_SWEEP,
        animationSpec = infiniteRepeatable(tween(ORBIT_DURATION_MS, easing = LinearEasing)),
        label = "orbOrbit",
    )
    val cometAngle by motion.animateFloat(
        initialValue = 0f,
        targetValue = FULL_SWEEP,
        animationSpec = infiniteRepeatable(tween(COMET_DURATION_MS, easing = LinearEasing)),
        label = "orbComet",
    )
    val bob by motion.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "orbBob",
    )
    val arcBrush = remember { Brush.sweepGradient(listOf(Icon3DSkyStart, AppMainColor, Icon3DVioletEnd, Icon3DSkyStart)) }

    Box(
        modifier = modifier.size(OrbSize),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val outer = size.minDimension / 2f - 18.dp.toPx()
            val stroke = 14.dp.toPx()
            val ringRadius = outer - 16.dp.toPx()
            drawCircle(color = AppMainColor.copy(alpha = GLOW_ALPHA), radius = outer + 12.dp.toPx(), center = center + Offset(0f, 8.dp.toPx()))
            drawCircle(
                brush = Brush.verticalGradient(
                    listOf(colors.pedestalHighlight, colors.pedestalShade),
                    startY = center.y - outer,
                    endY = center.y + outer,
                ),
                radius = outer,
                center = center,
            )
            drawCircle(color = colors.mutedBackground, radius = ringRadius + stroke, center = center)
            drawCircle(color = colors.stroke, radius = ringRadius, center = center, style = Stroke(stroke))
            val arcTopLeft = Offset(center.x - ringRadius, center.y - ringRadius)
            val arcSize = Size(ringRadius * 2f, ringRadius * 2f)
            drawArc(
                brush = arcBrush,
                startAngle = START_ANGLE,
                sweepAngle = FULL_SWEEP * animatedProgress,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(stroke, cap = StrokeCap.Round),
            )
            if (!isFinished) {
                drawArc(
                    color = Color.White.copy(alpha = COMET_ALPHA),
                    startAngle = cometAngle,
                    sweepAngle = COMET_SWEEP,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(stroke / 3f, cap = StrokeCap.Round),
                )
            }
        }

        OrbitGlyphs.forEachIndexed { index, (glyph, palette) ->
            val angle = (orbitAngle + index * (FULL_SWEEP / OrbitGlyphs.size)) * DEGREES_TO_RADIANS
            Icon3D(
                iconRes = glyph,
                palette = palette,
                size = OrbitTileSize,
                modifier = Modifier
                    .offset {
                        val radius = OrbitRadius.toPx()
                        IntOffset((cos(angle) * radius).roundToInt(), (sin(angle) * radius).roundToInt())
                    }
                    .graphicsLayer {
                        alpha = if (isFinished) 0f else 1f
                        rotationZ = bob * 2f
                    },
            )
        }

        Box(
            modifier = Modifier
                .graphicsLayer { translationY = bob.dp.toPx() / 2f }
                .size(DiscSize)
                .shadow(elevation = 14.dp, shape = CircleShape, ambientColor = colors.contactShadow, spotColor = colors.contactShadow)
                .background(
                    Brush.verticalGradient(listOf(colors.pedestalHighlight, MaterialTheme.colorScheme.secondaryContainer)),
                    CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedContent(
                targetState = isFinished,
                transitionSpec = {
                    (fadeIn() + scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy))) togetherWith fadeOut()
                },
                label = "orbCenter",
            ) { finished ->
                if (finished) {
                    Icon3D(iconRes = R.drawable.ic_hero_glyph_check, palette = Icon3DPalette.Mint, size = 64.dp)
                } else {
                    OrbReadout(bytes = bytes, progress = animatedProgress)
                }
            }
        }
    }
}

@Composable
private fun OrbReadout(bytes: Long, progress: Float) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = bytes.formatStorageSize(),
            style = MaterialTheme.typography.headlineSmall.copy(
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onBackground,
            ),
            maxLines = 1,
        )
        Text(
            text = stringResource(R.string.junk_clean_being_cleaned),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
            maxLines = 1,
        )
        Text(
            text = NumberFormat.getPercentInstance().format(progress),
            modifier = Modifier
                .padding(top = 8.dp)
                .clip(ChipShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = CHIP_ALPHA))
                .padding(horizontal = 12.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 11.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
            ),
        )
    }
}
