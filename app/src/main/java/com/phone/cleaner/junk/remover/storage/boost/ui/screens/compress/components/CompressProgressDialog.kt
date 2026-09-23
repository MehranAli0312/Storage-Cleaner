package com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.components

import androidx.annotation.StringRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.Icon3D
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.BrandGradient
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private const val COMPLETE_PERCENT = 100
private const val PROGRESS_ANIMATION_MS = 350
private const val COMPLETE_HOLD_MS = 450L
private const val SPIN_DURATION_MS = 1100
private const val FULL_SWEEP = 360f
private const val START_ANGLE = -90f
private const val INDETERMINATE_SWEEP = 90f
private val DialogShape = RoundedCornerShape(28.dp)
private val ButtonShape = RoundedCornerShape(22.dp)
private val PillShape = RoundedCornerShape(15.dp)
private val RingSize = 112.dp
private val RingStroke = 12.dp

@Composable
fun CompressProgressDialog(
    progress: Int?,
    @StringRes titleRes: Int,
    sizesLabel: String,
    onCancel: () -> Unit,
    onCompleted: () -> Unit = {},
) {
    val animatedProgress = remember { Animatable(0f) }
    val currentOnCompleted by rememberUpdatedState(onCompleted)
    val displayedPercent = (animatedProgress.value * COMPLETE_PERCENT).roundToInt()
    val isComplete = progress != null && displayedPercent >= COMPLETE_PERCENT

    LaunchedEffect(progress) {
        val target = progress?.coerceIn(0, COMPLETE_PERCENT) ?: return@LaunchedEffect
        animatedProgress.animateTo(
            targetValue = target / COMPLETE_PERCENT.toFloat(),
            animationSpec = tween(durationMillis = PROGRESS_ANIMATION_MS, easing = LinearEasing),
        )
        if (target == COMPLETE_PERCENT) {
            delay(COMPLETE_HOLD_MS)
            currentOnCompleted()
        }
    }

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(DialogShape)
                .background(MaterialTheme.colorScheme.secondaryContainer)
                .padding(horizontal = 24.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ProgressRing(
                fraction = if (progress == null) null else animatedProgress.value,
                label = if (progress == null) null else stringResource(R.string.percent_label, displayedPercent),
            )
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = stringResource(if (isComplete) R.string.compression_complete else titleRes),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(
                    if (isComplete) R.string.compression_ready_hint else R.string.compressing_video_hint,
                ),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = sizesLabel,
                modifier = Modifier
                    .clip(PillShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(horizontal = 16.dp, vertical = 7.dp),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
                maxLines = 1,
            )
            if (!isComplete) {
                Spacer(modifier = Modifier.height(18.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(ButtonShape)
                        .border(1.5.dp, AppTheme.extendedColors.cardBorder, ButtonShape)
                        .bounceClick(onClick = onCancel),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.compress_cancel),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun ProgressRing(
    fraction: Float?,
    label: String?,
) {
    val trackColor = AppTheme.extendedColors.pedestalShade
    val rotation by rememberInfiniteTransition(label = "compressSpin").animateFloat(
        initialValue = 0f,
        targetValue = FULL_SWEEP,
        animationSpec = infiniteRepeatable(tween(SPIN_DURATION_MS, easing = LinearEasing), RepeatMode.Restart),
        label = "compressSpinAngle",
    )
    val brush = Brush.linearGradient(BrandGradient.colors)
    Box(modifier = Modifier.size(RingSize), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(RingSize)) {
            val stroke = RingStroke.toPx()
            val inset = stroke / 2
            val arcSize = Size(size.width - stroke, size.height - stroke)
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = FULL_SWEEP,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke),
            )
            drawArc(
                brush = brush,
                startAngle = if (fraction == null) rotation else START_ANGLE,
                sweepAngle = if (fraction == null) INDETERMINATE_SWEEP else fraction * FULL_SWEEP,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
        }
        if (label != null) {
            Text(
                text = label,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
            )
        } else {
            Icon3D(
                iconRes = R.drawable.ic_compress_glyph,
                palette = Icon3DPalette.Violet,
                size = 44.dp,
            )
        }
    }
}
