package com.phone.cleaner.junk.remover.storage.boost.ui.screens.success.components

import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.FloatingIcon3D
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DAmberStart
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DRoseStart
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DSkyStart
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DTealStart
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DVioletStart
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import java.text.NumberFormat
import kotlin.random.Random

private val ConfettiColors = listOf(Icon3DAmberStart, Icon3DSkyStart, Icon3DRoseStart, Icon3DVioletStart, Icon3DTealStart)
private const val CONFETTI_COUNT = 26
private const val CONFETTI_SEED = 7
private const val CONFETTI_DURATION_MS = 3600
private const val COUNT_UP_MS = 1100
private const val GLOW_OUTER_ALPHA = 0.08f
private const val GLOW_INNER_ALPHA = 0.12f
private const val ENTRY_SCALE = 0.4f

private data class ConfettiPiece(
    val x: Float,
    val phase: Float,
    val speed: Float,
    val spin: Float,
    val color: Color,
)

@Composable
internal fun SuccessCelebration(
    deletedCount: Int,
    freedBytes: Long,
    modifier: Modifier = Modifier,
    @StringRes titleRes: Int = R.string.success_title,
    @StringRes countCaptionRes: Int = R.string.success_removed_caption,
    @PluralsRes countRes: Int = R.plurals.success_items_removed_count,
    @StringRes bodyRes: Int = R.string.success_body,
) {
    val accent = AppTheme.extendedColors.accentGreen
    val entry = remember { Animatable(ENTRY_SCALE) }
    val countUp = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        entry.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
    }
    LaunchedEffect(Unit) {
        countUp.animateTo(1f, tween(COUNT_UP_MS, easing = FastOutSlowInEasing))
    }
    val showsBytes = freedBytes > 0L
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp),
            contentAlignment = Alignment.Center,
        ) {
            ConfettiLayer(modifier = Modifier.matchParentSize())
            Canvas(modifier = Modifier.matchParentSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                drawCircle(color = accent.copy(alpha = GLOW_OUTER_ALPHA), radius = 86.dp.toPx(), center = center)
                drawCircle(color = accent.copy(alpha = GLOW_INNER_ALPHA), radius = 62.dp.toPx(), center = center)
            }
            FloatingIcon3D(
                iconRes = R.drawable.ic_hero_glyph_check,
                palette = Icon3DPalette.Mint,
                iconSize = 92.dp,
                boxSize = 140.dp,
                sparkleTint = accent,
                modifier = Modifier.graphicsLayer {
                    scaleX = entry.value
                    scaleY = entry.value
                },
            )
        }
        Text(
            text = stringResource(titleRes),
            style = MaterialTheme.typography.headlineMedium.copy(
                fontSize = 30.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onBackground,
            ),
        )
        Text(
            text = stringResource(if (showsBytes) R.string.success_freed_caption else countCaptionRes),
            modifier = Modifier.padding(top = 14.dp),
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
        )
        Text(
            text = if (showsBytes) {
                (freedBytes * countUp.value).toLong().formatStorageSize()
            } else {
                pluralStringResource(
                    countRes,
                    deletedCount,
                    NumberFormat.getIntegerInstance().format((deletedCount * countUp.value).toInt()),
                )
            },
            style = MaterialTheme.typography.displaySmall.copy(
                fontSize = if (showsBytes) 40.sp else 30.sp,
                fontWeight = FontWeight.Black,
                color = accent,
                textAlign = TextAlign.Center,
            ),
            maxLines = 1,
        )
        Text(
            text = stringResource(bodyRes),
            modifier = Modifier.padding(top = 6.dp),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 12.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            ),
        )
    }
}

@Composable
private fun ConfettiLayer(modifier: Modifier = Modifier) {
    val pieces = remember {
        val random = Random(CONFETTI_SEED)
        List(CONFETTI_COUNT) {
            ConfettiPiece(
                x = random.nextFloat(),
                phase = random.nextFloat(),
                speed = 0.6f + random.nextFloat() * 0.8f,
                spin = 180f + random.nextFloat() * 360f,
                color = ConfettiColors[it % ConfettiColors.size],
            )
        }
    }
    val fall by rememberInfiniteTransition(label = "confetti").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(CONFETTI_DURATION_MS, easing = LinearEasing)),
        label = "confettiFall",
    )
    Canvas(modifier = modifier) {
        val pieceSize = Size(6.dp.toPx(), 11.dp.toPx())
        pieces.forEach { piece ->
            val travel = (fall * piece.speed + piece.phase) % 1f
            val topLeft = Offset(piece.x * size.width, travel * size.height - pieceSize.height)
            rotate(degrees = travel * piece.spin, pivot = topLeft + Offset(pieceSize.width / 2f, pieceSize.height / 2f)) {
                drawRoundRect(
                    color = piece.color.copy(alpha = 1f - travel * 0.6f),
                    topLeft = topLeft,
                    size = pieceSize,
                    cornerRadius = CornerRadius(2.dp.toPx()),
                )
            }
        }
    }
}
