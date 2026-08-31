package com.phone.cleaner.junk.remover.storage.boost.domain.models

/** Which way a camera points, as the camera stack classifies its lens. */
enum class CameraFacing {
    BACK,
    FRONT,
    EXTERNAL,
}

/**
 * One camera's published characteristics.
 *
 * Every field is optional because the camera stack only guarantees a subset of keys: a
 * device may report a sensor size and no aperture, or a zoom range and no physical size.
 */
data class CameraSpecs(
    val id: String,
    val facing: CameraFacing,
    val resolutionWidth: Int?,
    val resolutionHeight: Int?,
    val sensorWidthMm: Float?,
    val sensorHeightMm: Float?,
    val aperture: Float?,
    val focalLengthsMm: List<Float>,
    val capabilities: List<String>,
    val sensorOrientationDegrees: Int?,
    val flashAvailable: Boolean?,
    val maxDigitalZoom: Float?,
)
