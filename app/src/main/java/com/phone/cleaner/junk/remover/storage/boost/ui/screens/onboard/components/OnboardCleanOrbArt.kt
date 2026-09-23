package com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppSecondaryColor
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.ExtendedColors
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.OrbHighlight
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.OrbRimGlow
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.OrbViolet
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.SoftAccentLight
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.White

private const val ORB_RADIUS = 88f
private const val MAIN_SPARKLE_RADIUS = 38f
private val MainSparkleCenter = Offset(150f, 136f)

private val mainSparkle = sparklePath(MainSparkleCenter, MAIN_SPARKLE_RADIUS)
private val topSparkle = sparklePath(Offset(192f, 104f), 12f)
private val lowSparkle = sparklePath(Offset(114f, 182.5f), 6.5f)

private val mainSparkleBrush = Brush.verticalGradient(
    colors = listOf(White, SoftAccentLight),
    startY = MainSparkleCenter.y - MAIN_SPARKLE_RADIUS,
    endY = MainSparkleCenter.y + MAIN_SPARKLE_RADIUS,
)

internal fun DrawScope.drawCleanOrbArt(colors: ExtendedColors) {
    drawOrbitHalf(front = false)
    drawGlossySphere(ArtFocus, ORB_RADIUS, colors.glowPrimary)
    drawPath(mainSparkle, mainSparkleBrush)
    drawPath(topSparkle, White)
    drawPath(lowSparkle, White, alpha = 0.85f)
    drawOrbitHalf(front = true)
    drawCircle(AppSecondaryColor, radius = 5f, center = OrbitEndPoint)
    drawMiniOrb(Offset(36f, 66f), 11f, OrbRimGlow, OrbViolet)
    drawMiniOrb(Offset(272f, 204f), 15f, OrbHighlight, AppMainColor)
    drawCircle(AppMainColor.copy(alpha = 0.6f), radius = 5f, center = Offset(262f, 44f))
    drawCircle(AppSecondaryColor.copy(alpha = 0.5f), radius = 4f, center = Offset(52f, 212f))
}
