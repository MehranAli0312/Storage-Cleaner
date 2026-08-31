package com.phone.cleaner.junk.remover.storage.boost.ui.screens.deviceInfo.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.ProcessorSpecs
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.deviceInfo.models.DeviceInfoRowItem
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.DeviceInfoContent
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.ProcessorLoadUiState
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor

/**
 * The CPU: what it is, and what it has been doing for the last minute.
 *
 * The chart's baseline is the CPU's own minimum clock rather than zero, because that is
 * the floor the hardware actually idles at — drawing from zero would waste most of the
 * plot on a range the processor never enters.
 */
@Composable
internal fun ProcessorInfoTab(
    content: DeviceInfoContent<ProcessorSpecs>,
    load: ProcessorLoadUiState,
    modifier: Modifier = Modifier,
) {
    when (content) {
        DeviceInfoContent.Loading -> DeviceInfoShimmer(
            rowCount = 8,
            modifier = modifier,
            showIllustration = false,
        )

        DeviceInfoContent.Unavailable -> DeviceInfoUnavailable(
            messageRes = R.string.device_info_processor_unavailable,
            modifier = modifier,
        )

        is DeviceInfoContent.Ready -> DeviceInfoTabContent(
            rows = processorRows(content.value, load),
            modifier = modifier,
            header = {
                ProcessorHeader(specs = content.value, load = load)
            },
        )
    }
}

@Composable
private fun ProcessorHeader(
    specs: ProcessorSpecs,
    load: ProcessorLoadUiState,
) {
    val minKHz = specs.minFrequencyKHz
    val maxKHz = specs.maxFrequencyKHz

    // Without a published range there is no scale to draw against, so the chart is left
    // out rather than plotted on an invented one.
    if (minKHz != null && maxKHz != null && maxKHz > minKHz) {
        DeviceInfoLineChart(
            series = listOf(
                ChartSeries(
                    values = load.frequencySamplesKHz.map { it.toFloat() },
                    color = AppMainColor,
                ),
            ),
            minValue = minKHz.toFloat(),
            maxValue = maxKHz.toFloat(),
            axisLabels = listOfNotNull(
                frequencyMhzText(maxKHz),
                frequencyMhzText((minKHz + maxKHz) / 2),
                frequencyMhzText(minKHz),
            ),
            modifier = Modifier.padding(horizontal = 10.dp),
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 40.dp, vertical = 18.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DeviceInfoStat(
            labelRes = R.string.device_info_utilization,
            reading = utilizationReading(load.utilizationPercent),
        )

        DeviceInfoStatDivider()

        DeviceInfoStat(
            labelRes = R.string.device_info_speed,
            reading = frequencyReading(specs.maxFrequencyKHz),
        )

        DeviceInfoStatDivider()

        DeviceInfoStat(
            labelRes = R.string.device_info_usage,
            reading = frequencyReading(load.currentFrequencyKHz),
        )
    }
}

@Composable
private fun processorRows(
    specs: ProcessorSpecs,
    load: ProcessorLoadUiState,
): List<DeviceInfoRowItem> = listOf(
    DeviceInfoRowItem(
        R.string.device_info_cpu_abi,
        specs.abis.takeIf { it.isNotEmpty() }?.joinToString(", "),
    ),
    DeviceInfoRowItem(
        R.string.device_info_cpu_type,
        if (specs.is64Bit) {
            stringResource(R.string.device_info_cpu_type_64)
        } else {
            stringResource(R.string.device_info_cpu_type_32)
        },
    ),
    DeviceInfoRowItem(R.string.device_info_cpu_architecture, specs.architecture),
    DeviceInfoRowItem(R.string.device_info_cores, specs.coreCount.toString()),
    DeviceInfoRowItem(R.string.device_info_cpu_governor, specs.governor),
    DeviceInfoRowItem(
        R.string.device_info_max_frequency,
        frequencyMhzText(specs.maxFrequencyKHz),
    ),
    DeviceInfoRowItem(
        R.string.device_info_min_frequency,
        frequencyMhzText(specs.minFrequencyKHz),
    ),
    DeviceInfoRowItem(
        R.string.device_info_current_frequency,
        frequencyMhzText(load.currentFrequencyKHz),
    ),
)
