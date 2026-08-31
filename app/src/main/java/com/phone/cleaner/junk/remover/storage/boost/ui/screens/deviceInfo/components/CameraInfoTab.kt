package com.phone.cleaner.junk.remover.storage.boost.ui.screens.deviceInfo.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CameraFacing
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CameraSpecs
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.deviceInfo.models.DeviceInfoRowItem
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.DeviceInfoContent

/**
 * The device's main camera, as the camera stack describes it.
 *
 * A modern phone publishes several logical cameras — wide, ultra-wide, depth — and the
 * design shows one card, so the rear lens is the one described. It is what a spec sheet
 * means by "the camera"; the first camera the stack lists stands in on a device that has
 * no rear lens at all.
 */
@Composable
internal fun CameraInfoTab(
    content: DeviceInfoContent<List<CameraSpecs>>,
    modifier: Modifier = Modifier,
) {
    when (content) {
        DeviceInfoContent.Loading -> DeviceInfoShimmer(rowCount = 8, modifier = modifier)

        DeviceInfoContent.Unavailable -> DeviceInfoUnavailable(
            messageRes = R.string.device_info_camera_unavailable,
            modifier = modifier,
        )

        is DeviceInfoContent.Ready -> {
            val camera = content.value.firstOrNull { it.facing == CameraFacing.BACK }
                ?: content.value.first()

            DeviceInfoTabContent(
                rows = cameraRows(camera),
                modifier = modifier,
                header = {
                    DeviceInfoIllustration(R.raw.camera_info)
                },
            )
        }
    }
}

@Composable
private fun cameraRows(camera: CameraSpecs): List<DeviceInfoRowItem> = listOf(
    DeviceInfoRowItem(R.string.device_info_camera_resolution, resolutionText(camera)),
    DeviceInfoRowItem(
        R.string.device_info_camera_sensor_size,
        sensorSizeText(camera.sensorWidthMm, camera.sensorHeightMm),
    ),
    DeviceInfoRowItem(R.string.device_info_camera_aperture, apertureText(camera.aperture)),
    DeviceInfoRowItem(
        R.string.device_info_camera_focal_length,
        focalLengthsText(camera.focalLengthsMm),
    ),
    DeviceInfoRowItem(
        R.string.device_info_camera_capabilities,
        camera.capabilities.takeIf { it.isNotEmpty() }?.joinToString(", "),
    ),
    DeviceInfoRowItem(
        R.string.device_info_camera_sensor_orientation,
        camera.sensorOrientationDegrees?.let {
            stringResource(R.string.device_info_degrees, it)
        },
    ),
    DeviceInfoRowItem(R.string.device_info_camera_flash, yesNoText(camera.flashAvailable)),
    DeviceInfoRowItem(R.string.device_info_camera_max_zoom, zoomText(camera.maxDigitalZoom)),
)

/** "4000 x 3000". */
@Composable
private fun resolutionText(camera: CameraSpecs): String? {
    val width = camera.resolutionWidth ?: return null
    val height = camera.resolutionHeight ?: return null
    return stringResource(R.string.device_info_resolution_pixels, width, height)
}
