package com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.launch

private const val MAX_TILT_DEGREES = 5f
private const val PRESSED_SCALE = 0.98f
private const val CAMERA_DISTANCE_FACTOR = 14f
private const val HALF = 0.5f
private val TiltSpring = spring<Float>(
    dampingRatio = Spring.DampingRatioMediumBouncy,
    stiffness = Spring.StiffnessMediumLow,
)

private data class TiltTarget(val rotationX: Float, val rotationY: Float, val scale: Float)

private val RestingTilt = TiltTarget(rotationX = 0f, rotationY = 0f, scale = 1f)

private fun tiltToward(position: Offset, size: IntSize, maxDegrees: Float): TiltTarget {
    if (size.width == 0 || size.height == 0) return RestingTilt
    val horizontal = ((position.x / size.width) - HALF).coerceIn(-HALF, HALF) * 2f
    val vertical = ((position.y / size.height) - HALF).coerceIn(-HALF, HALF) * 2f
    return TiltTarget(
        rotationX = -vertical * maxDegrees,
        rotationY = horizontal * maxDegrees,
        scale = PRESSED_SCALE,
    )
}

internal fun Modifier.pressTilt(maxDegrees: Float = MAX_TILT_DEGREES): Modifier = composed {
    val rotationX = remember { Animatable(0f) }
    val rotationY = remember { Animatable(0f) }
    val scale = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()

    fun animateTo(target: TiltTarget) {
        scope.launch { rotationX.animateTo(target.rotationX, TiltSpring) }
        scope.launch { rotationY.animateTo(target.rotationY, TiltSpring) }
        scope.launch { scale.animateTo(target.scale, TiltSpring) }
    }

    this
        .pointerInput(maxDegrees) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                animateTo(tiltToward(down.position, size, maxDegrees))
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Final)
                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                    val scrolledAway = change.isConsumed && change.positionChanged()
                    if (!change.pressed || scrolledAway) break
                    animateTo(tiltToward(change.position, size, maxDegrees))
                }
                animateTo(RestingTilt)
            }
        }
        .graphicsLayer {
            this.rotationX = rotationX.value
            this.rotationY = rotationY.value
            scaleX = scale.value
            scaleY = scale.value
            cameraDistance = CAMERA_DISTANCE_FACTOR * density
        }
}
