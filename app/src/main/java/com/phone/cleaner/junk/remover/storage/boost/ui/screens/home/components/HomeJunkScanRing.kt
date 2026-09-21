package com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models.HomeJunkRingValue
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme

private val RingStroke = 7.dp
private val RippleStroke = 4.dp
private val PermissionIconSize = 30.dp
private const val SWEEP_START_DEGREES = -90f
private const val FULL_SWEEP_DEGREES = 360f
private const val TRACK_ARC_ALPHA = 0.7f
private const val PERCENT_MAX = 100f

private const val FILL_ENTER_MILLIS = 560
private const val FILL_ENTER_DELAY_MILLIS = 240
private const val FILL_EXIT_MILLIS = 200
private const val FILL_START_SCALE = 0.84f
private const val FILL_CENTER_ALPHA = 0.86f

private const val RIPPLE_CYCLE_MILLIS = 2600
private const val RIPPLE_START_SCALE = 0.96f
private const val RIPPLE_END_SCALE = 1.18f
private const val RIPPLE_PHASE_STEP = 1f / 3f
private const val RIPPLE_FADE_IN_PORTION = 0.18f
private const val RIPPLE_STROKE_DECAY = 0.35f
private const val RIPPLE_FILL_ALPHA = 0.22f
private val RippleLayerAlphas = listOf(0.95f, 0.65f, 0.4f)
private const val RING_DIAMETER_FRACTION = 1f / RIPPLE_END_SCALE
private const val MIN_DRAW_RADIUS_PX = 0.5f

private const val ATTENTION_PULSE_COUNT = 3
private const val ATTENTION_PULSE_MILLIS = 230
private const val ATTENTION_MIN_ALPHA = 0.25f
private const val ATTENTION_MAX_SCALE = 1.12f

@Composable
fun HomeJunkScanRing(
    value: HomeJunkRingValue,
    modifier: Modifier = Modifier,
    attentionTrigger: Int = 0,
) {
    val colorScheme = MaterialTheme.colorScheme
    val isScanning = value is HomeJunkRingValue.Scanning
    val targetFraction = if (value is HomeJunkRingValue.Scanning) {
        value.progress / PERCENT_MAX
    } else {
        1f
    }
    val sweepFraction by animateFloatAsState(
        targetValue = targetFraction.coerceIn(0f, 1f),
        label = "junkScanSweep",
    )
    val fillProgress by animateFloatAsState(
        targetValue = if (isScanning) 0f else 1f,
        animationSpec = if (isScanning) {
            tween(durationMillis = FILL_EXIT_MILLIS, easing = LinearEasing)
        } else {
            tween(
                durationMillis = FILL_ENTER_MILLIS,
                delayMillis = FILL_ENTER_DELAY_MILLIS,
                easing = FastOutSlowInEasing,
            )
        },
        label = "junkScanFill",
    )
    val ripplePhase by rememberInfiniteTransition(label = "junkScanRipple").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = RIPPLE_CYCLE_MILLIS, easing = LinearEasing),
        ),
        label = "junkScanRipplePhase",
    )

    val attention = remember { Animatable(0f) }
    LaunchedEffect(attentionTrigger) {
        if (attentionTrigger == 0) return@LaunchedEffect
        attention.snapTo(0f)
        repeat(ATTENTION_PULSE_COUNT) {
            attention.animateTo(
                targetValue = 1f,
                animationSpec = tween(ATTENTION_PULSE_MILLIS, easing = FastOutSlowInEasing),
            )
            attention.animateTo(
                targetValue = 0f,
                animationSpec = tween(ATTENTION_PULSE_MILLIS, easing = FastOutSlowInEasing),
            )
        }
    }

    val trackColor = AppTheme.extendedColors.stroke
    val accentColor = colorScheme.primary
    val arcBrush = remember(accentColor) {
        Brush.verticalGradient(
            colors = listOf(accentColor.copy(alpha = TRACK_ARC_ALPHA), accentColor),
        )
    }
    val contentColor = lerp(LocalContentColor.current, colorScheme.onPrimary, fillProgress)

    Box(
        modifier = modifier.aspectRatio(1f),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            modifier = Modifier
                .matchParentSize()
        ) {
            val stroke = Stroke(width = RingStroke.toPx(), cap = StrokeCap.Round)
            val ringCenter = Offset(size.width / 2f, size.height / 2f)
            val rippleHeadroom = RippleStroke.toPx() / 2f
            val ringRadius = (size.minDimension / 2f - rippleHeadroom) / RIPPLE_END_SCALE
            if (ringRadius < MIN_DRAW_RADIUS_PX) return@Canvas
            val arcTopLeft = Offset(ringCenter.x - ringRadius, ringCenter.y - ringRadius)
            val arcSize = Size(ringRadius * 2f, ringRadius * 2f)

            if (fillProgress > 0f) {
                RippleLayerAlphas.forEachIndexed { layer, layerAlpha ->
                    val phase = (ripplePhase + layer * RIPPLE_PHASE_STEP) % 1f
                    val rippleAlpha = layerAlpha * rippleEnvelope(phase) * fillProgress
                    if (rippleAlpha > 0f) {
                        val rippleRadius = ringRadius * valueBetween(
                            RIPPLE_START_SCALE,
                            RIPPLE_END_SCALE,
                            FastOutSlowInEasing.transform(phase),
                        )
                        drawCircle(
                            color = accentColor,
                            radius = rippleRadius,
                            center = ringCenter,
                            alpha = rippleAlpha * RIPPLE_FILL_ALPHA,
                        )
                        drawCircle(
                            color = accentColor,
                            radius = rippleRadius,
                            center = ringCenter,
                            alpha = rippleAlpha,
                            style = Stroke(
                                width = RippleStroke.toPx() * (1f - phase * RIPPLE_STROKE_DECAY),
                            ),
                        )
                    }
                }
            }

            drawArc(
                color = trackColor,
                startAngle = SWEEP_START_DEGREES,
                sweepAngle = FULL_SWEEP_DEGREES,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = stroke,
            )

            if (fillProgress > 0f) {
                val fillRadius = ringRadius * valueBetween(FILL_START_SCALE, 1f, fillProgress)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(accentColor.copy(alpha = FILL_CENTER_ALPHA), accentColor),
                        center = ringCenter,
                        radius = fillRadius,
                    ),
                    radius = fillRadius,
                    center = ringCenter,
                    alpha = fillProgress,
                )
            }

            drawArc(
                brush = arcBrush,
                startAngle = SWEEP_START_DEGREES,
                sweepAngle = FULL_SWEEP_DEGREES * sweepFraction,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = stroke,
            )
        }

        ScanRingLabels(
            modifier = Modifier
                .fillMaxSize(RING_DIAMETER_FRACTION)
                .padding(RingStroke),
            value = value,
            contentColor = contentColor,
            accentColor = accentColor,
            attentionFraction = { attention.value },
        )
    }
}

@Composable
private fun ScanRingLabels(
    value: HomeJunkRingValue,
    contentColor: Color,
    accentColor: Color,
    attentionFraction: () -> Float,
    modifier: Modifier = Modifier,
) {
    val attention = attentionFraction()
    val labelColor = lerp(contentColor, accentColor, attention)

    Column(
        modifier = modifier
            .graphicsLayer {
                val scale = valueBetween(1f, ATTENTION_MAX_SCALE, attention)
                scaleX = scale
                scaleY = scale
                alpha = valueBetween(1f, ATTENTION_MIN_ALPHA, attention)
            },
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (value is HomeJunkRingValue.PermissionRequired) {
            Image(
                painter = painterResource(R.drawable.ic_warning),
                contentDescription = null,
                modifier = Modifier.size(PermissionIconSize),
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.permission_needed),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 14.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = labelColor,
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            return@Column
        }

        val isScanning = value is HomeJunkRingValue.Scanning

        Text(
            text = when (value) {
                is HomeJunkRingValue.Scanning -> stringResource(
                    R.string.junk_scan_percent,
                    value.progress,
                )

                is HomeJunkRingValue.Result -> value.sizeLabel
                HomeJunkRingValue.PermissionRequired -> ""
            },
            style = MaterialTheme.typography.titleSmall.copy(
                fontSize = if (isScanning) 15.sp else 22.sp,
                lineHeight = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                color = labelColor,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = if (isScanning) {
                stringResource(R.string.scanning)
            } else {
                stringResource(R.string.home_junk_clean)
            },
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 16.sp,
                lineHeight = 10.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                color = labelColor,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun rippleEnvelope(phase: Float): Float {
    val fadeIn = (phase / RIPPLE_FADE_IN_PORTION).coerceIn(0f, 1f)
    return fadeIn * (1f - phase)
}

private fun valueBetween(start: Float, end: Float, fraction: Float): Float =
    start + (end - start) * fraction.coerceIn(0f, 1f)
