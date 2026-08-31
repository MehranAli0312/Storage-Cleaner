package com.phone.cleaner.junk.remover.storage.boost.data.local.deviceInfo

import android.content.Context
import android.graphics.ImageFormat
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.hardware.camera2.CameraMetadata
import android.hardware.camera2.params.StreamConfigurationMap
import android.util.Size
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CameraFacing
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CameraSpecs

/**
 * What each camera publishes about itself through Camera2.
 *
 * Reading characteristics needs no camera permission — the app never opens a camera, it
 * only asks the stack to describe one. Every key is optional in the Camera2 contract, so
 * each is read defensively and left null when the device does not report it.
 */
class CameraSpecsDataSource(
    private val context: Context,
) {

    /** Every camera the stack will describe, rear lenses first, then front, then external. */
    fun getCameraSpecs(): List<CameraSpecs> {
        val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
            ?: return emptyList()

        val ids = runCatching { cameraManager.cameraIdList }.getOrNull().orEmpty()

        return ids
            .mapNotNull { id -> specsFor(cameraManager, id) }
            .sortedBy { it.facing.ordinal }
    }

    private fun specsFor(cameraManager: CameraManager, id: String): CameraSpecs? {
        val characteristics = runCatching {
            cameraManager.getCameraCharacteristics(id)
        }.getOrNull() ?: return null

        val sensorSize = characteristics.get(CameraCharacteristics.SENSOR_INFO_PHYSICAL_SIZE)
        val resolution = largestResolution(characteristics)

        return CameraSpecs(
            id = id,
            facing = characteristics.facing(),
            resolutionWidth = resolution?.width,
            resolutionHeight = resolution?.height,
            sensorWidthMm = sensorSize?.width,
            sensorHeightMm = sensorSize?.height,
            aperture = characteristics
                .get(CameraCharacteristics.LENS_INFO_AVAILABLE_APERTURES)
                ?.minOrNull(),
            focalLengthsMm = characteristics
                .get(CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS)
                ?.toList()
                .orEmpty(),
            capabilities = characteristics.capabilityNames(),
            sensorOrientationDegrees = characteristics
                .get(CameraCharacteristics.SENSOR_ORIENTATION),
            flashAvailable = characteristics.get(CameraCharacteristics.FLASH_INFO_AVAILABLE),
            maxDigitalZoom = characteristics
                .get(CameraCharacteristics.SCALER_AVAILABLE_MAX_DIGITAL_ZOOM),
        )
    }

    /**
     * The largest still capture the camera offers, which is what a spec sheet calls its
     * resolution. The pixel array is the fallback: it is the sensor's own size, which some
     * devices report when they publish no JPEG stream configuration.
     */
    private fun largestResolution(characteristics: CameraCharacteristics): Size? {
        val configurationMap: StreamConfigurationMap? = runCatching {
            characteristics.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP)
        }.getOrNull()

        val jpegSizes = runCatching {
            configurationMap?.getOutputSizes(ImageFormat.JPEG)
        }.getOrNull().orEmpty()

        return jpegSizes.maxByOrNull { it.width.toLong() * it.height }
            ?: characteristics.get(CameraCharacteristics.SENSOR_INFO_PIXEL_ARRAY_SIZE)
    }

    private fun CameraCharacteristics.facing(): CameraFacing =
        when (get(CameraCharacteristics.LENS_FACING)) {
            CameraMetadata.LENS_FACING_FRONT -> CameraFacing.FRONT
            CameraMetadata.LENS_FACING_EXTERNAL -> CameraFacing.EXTERNAL
            else -> CameraFacing.BACK
        }

    private fun CameraCharacteristics.capabilityNames(): List<String> =
        get(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES)
            ?.toList()
            ?.mapNotNull { CAPABILITY_NAMES[it] }
            .orEmpty()

    private companion object {

        /**
         * Camera2 publishes capabilities as ints with no public name lookup, so the ones
         * worth showing are named here. Anything newer than this list is left out rather
         * than shown as a bare number.
         */
        val CAPABILITY_NAMES: Map<Int, String> = mapOf(
            CameraMetadata.REQUEST_AVAILABLE_CAPABILITIES_BACKWARD_COMPATIBLE
                to "Backward Compatible",
            CameraMetadata.REQUEST_AVAILABLE_CAPABILITIES_MANUAL_SENSOR to "Manual Sensor",
            CameraMetadata.REQUEST_AVAILABLE_CAPABILITIES_MANUAL_POST_PROCESSING
                to "Manual Post Processing",
            CameraMetadata.REQUEST_AVAILABLE_CAPABILITIES_RAW to "RAW",
            CameraMetadata.REQUEST_AVAILABLE_CAPABILITIES_PRIVATE_REPROCESSING
                to "Private Reprocessing",
            CameraMetadata.REQUEST_AVAILABLE_CAPABILITIES_READ_SENSOR_SETTINGS
                to "Read Sensor Settings",
            CameraMetadata.REQUEST_AVAILABLE_CAPABILITIES_BURST_CAPTURE to "Burst Capture",
            CameraMetadata.REQUEST_AVAILABLE_CAPABILITIES_YUV_REPROCESSING
                to "YUV Reprocessing",
            CameraMetadata.REQUEST_AVAILABLE_CAPABILITIES_DEPTH_OUTPUT to "Depth Output",
            CameraMetadata.REQUEST_AVAILABLE_CAPABILITIES_CONSTRAINED_HIGH_SPEED_VIDEO
                to "High Speed Video",
            CameraMetadata.REQUEST_AVAILABLE_CAPABILITIES_MOTION_TRACKING to "Motion Tracking",
            CameraMetadata.REQUEST_AVAILABLE_CAPABILITIES_LOGICAL_MULTI_CAMERA
                to "Logical Multi Camera",
            CameraMetadata.REQUEST_AVAILABLE_CAPABILITIES_MONOCHROME to "Monochrome",
            CameraMetadata.REQUEST_AVAILABLE_CAPABILITIES_SECURE_IMAGE_DATA to "Secure Image Data",
        )
    }
}
