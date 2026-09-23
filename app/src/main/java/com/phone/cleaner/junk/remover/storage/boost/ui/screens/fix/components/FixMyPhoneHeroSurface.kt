package com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.components

import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.FixLuxuryGold
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.FixLuxuryIndigo
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.FixLuxuryNight
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.FixLuxuryViolet
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DVioletEnd
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DVioletStart

private val HeroBrush = Brush.linearGradient(listOf(FixLuxuryNight, FixLuxuryIndigo, FixLuxuryViolet))
private val HeroRing = Color.White.copy(alpha = 0.06f)
private val HeroGoldGlow = FixLuxuryGold.copy(alpha = 0.22f)

val FixHeroMutedText = Color.White.copy(alpha = 0.8f)

fun Modifier.fixHeroSurface(shape: Shape): Modifier = this
    .shadow(
        elevation = 14.dp,
        shape = shape,
        ambientColor = FixLuxuryIndigo,
        spotColor = FixLuxuryIndigo,
    )
    .clip(shape)
    .background(HeroBrush)
    .drawBehind {
        val isRtl = layoutDirection == LayoutDirection.Rtl
        fun endX(fromEnd: Float) = if (isRtl) fromEnd else size.width - fromEnd
        drawCircle(
            color = HeroRing,
            radius = 115.dp.toPx(),
            center = Offset(endX(50.dp.toPx()), 45.dp.toPx()),
        )
        val glowCenter = Offset(endX(55.dp.toPx()), size.height * 0.6f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(HeroGoldGlow, Color.Transparent),
                center = glowCenter,
                radius = 60.dp.toPx(),
            ),
            radius = 60.dp.toPx(),
            center = glowCenter,
        )
    }

@Composable
fun fixAccentColor(): Color =
    if (MaterialTheme.colorScheme.background.luminance() < 0.5f) Icon3DVioletStart else Icon3DVioletEnd
