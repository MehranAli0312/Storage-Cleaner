package com.phone.cleaner.junk.remover.storage.boost.ui.screens.states

import com.phone.cleaner.junk.remover.storage.boost.domain.models.BatterySpecs
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CameraSpecs
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DeviceSpecs
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DisplaySpecs
import com.phone.cleaner.junk.remover.storage.boost.domain.models.NetworkSpecs
import com.phone.cleaner.junk.remover.storage.boost.domain.models.ProcessorSpecs

/**
 * What one tab of the Device Info screen has to show.
 *
 * [Unavailable] is a real outcome, not an error: a device with no camera, or one whose
 * kernel will not let an app read its CPU files, has nothing to display and says so.
 */
sealed interface DeviceInfoContent<out T> {

    data object Loading : DeviceInfoContent<Nothing>

    data object Unavailable : DeviceInfoContent<Nothing>

    data class Ready<T>(val value: T) : DeviceInfoContent<T>
}

/**
 * The live series behind the Processor tab's chart and stat row.
 *
 * Samples are newest-last and capped at [DeviceInfoUiState.CHART_SAMPLE_COUNT], which is
 * the span the chart's axis is labelled for.
 */
data class ProcessorLoadUiState(
    val utilizationPercent: Int? = null,
    val currentFrequencyKHz: Long? = null,
    val frequencySamplesKHz: List<Long> = emptyList(),
)

/** The live series behind the Network tab's chart and its receive / send readout. */
data class NetworkThroughputUiState(
    val receivedBytesPerSecond: Long = 0L,
    val sentBytesPerSecond: Long = 0L,
    val receivedSamples: List<Long> = emptyList(),
    val sentSamples: List<Long> = emptyList(),
)

data class DeviceInfoUiState(
    val device: DeviceInfoContent<DeviceSpecs> = DeviceInfoContent.Loading,
    val processor: DeviceInfoContent<ProcessorSpecs> = DeviceInfoContent.Loading,
    val processorLoad: ProcessorLoadUiState = ProcessorLoadUiState(),
    val battery: DeviceInfoContent<BatterySpecs> = DeviceInfoContent.Loading,
    val cameras: DeviceInfoContent<List<CameraSpecs>> = DeviceInfoContent.Loading,
    val display: DeviceInfoContent<DisplaySpecs> = DeviceInfoContent.Loading,
    val network: DeviceInfoContent<NetworkSpecs> = DeviceInfoContent.Loading,
    val networkThroughput: NetworkThroughputUiState = NetworkThroughputUiState(),
) {
    companion object {

        /** Sixty one-second samples, matching the "60s … Now" axis in the design. */
        const val CHART_SAMPLE_COUNT = 60
    }
}
