package com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.ui.common.Icon3D
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models.DuplicateCopyGroupItem
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models.DuplicateCopyKind
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.MediaPlaceholderLight
import kotlin.math.PI
import kotlin.math.sin

private val SheetShape = RoundedCornerShape(10.dp)
private val BarShape = RoundedCornerShape(3.dp)
private val EqualizerHeights = listOf(0.24f, 0.52f, 0.82f, 0.48f, 1f, 0.62f, 0.34f, 0.16f)
private const val EQUALIZER_DURATION_MS = 1_400
private const val EQUALIZER_MIN_SCALE = 0.55f
private const val EQUALIZER_PHASE_STEP = 0.37f
private const val EQUALIZER_BAR_ALPHA = 0.9f

@Composable
internal fun DuplicateCopyHeroVisual(
    kind: DuplicateCopyKind,
    topGroup: DuplicateCopyGroupItem?,
) {
    when (kind) {
        DuplicateCopyKind.AUDIO -> AudioEqualizer()
        DuplicateCopyKind.FILE -> FileSheetStack(topGroup = topGroup)
    }
}

@Composable
private fun AudioEqualizer() {
    val transition = rememberInfiniteTransition(label = "equalizer")
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(EQUALIZER_DURATION_MS, easing = LinearEasing), RepeatMode.Restart),
        label = "equalizerPulse",
    )
    Row(
        modifier = Modifier
            .height(92.dp)
            .floatingSway(),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        EqualizerHeights.forEachIndexed { index, height ->
            val wave = 0.5f + 0.5f * sin(2f * PI.toFloat() * (pulse + index * EQUALIZER_PHASE_STEP))
            val scale = EQUALIZER_MIN_SCALE + (1f - EQUALIZER_MIN_SCALE) * wave
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .height(92.dp * height)
                    .graphicsLayer { scaleY = scale }
                    .clip(BarShape)
                    .background(Color.White.copy(alpha = EQUALIZER_BAR_ALPHA)),
            )
        }
    }
}

@Composable
private fun FileSheetStack(topGroup: DuplicateCopyGroupItem?) {
    Box(
        modifier = Modifier
            .size(width = 110.dp, height = 104.dp)
            .floatingSway(),
        contentAlignment = Alignment.Center,
    ) {
        BlankSheet(modifier = Modifier.offset(x = (-22).dp, y = (-6).dp), rotation = -12f)
        BlankSheet(modifier = Modifier.offset(x = 24.dp, y = (-12).dp), rotation = 10f)
        Column(
            modifier = Modifier
                .size(width = 62.dp, height = 80.dp)
                .shadow(elevation = 10.dp, shape = SheetShape)
                .clip(SheetShape)
                .background(Color.White)
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            topGroup?.let { group ->
                Icon3D(iconRes = group.style.glyphRes, palette = group.style.palette, size = 38.dp)
            }
            SheetLine(modifier = Modifier.padding(top = 6.dp).fillMaxWidth())
            SheetLine(modifier = Modifier.padding(top = 4.dp).fillMaxWidth(0.7f))
        }
    }
}

@Composable
private fun BlankSheet(modifier: Modifier, rotation: Float) {
    Column(
        modifier = modifier
            .size(width = 56.dp, height = 72.dp)
            .graphicsLayer { rotationZ = rotation }
            .shadow(elevation = 8.dp, shape = SheetShape)
            .clip(SheetShape)
            .background(Color.White)
            .padding(10.dp),
    ) {
        SheetLine(modifier = Modifier.fillMaxWidth())
        SheetLine(modifier = Modifier.padding(top = 6.dp).fillMaxWidth(0.75f))
    }
}

@Composable
private fun SheetLine(modifier: Modifier) {
    Box(
        modifier = modifier
            .height(5.dp)
            .clip(BarShape)
            .background(MediaPlaceholderLight),
    )
}
