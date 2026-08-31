package com.phone.cleaner.junk.remover.storage.boost.ui.screens.deviceInfo.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.NetworkSpecs
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.deviceInfo.models.DeviceInfoRowItem
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.DeviceInfoContent
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.NetworkThroughputUiState
import java.util.Locale
import kotlin.math.pow

private val ReceiveColor = Color(0xFF0075FD)
private val SendColor = Color(0xFF14C900)

/**
 * The link the device is on, and what is flowing over it.
 *
 * Traffic is counted for the whole device, not for this app, which is what makes the two
 * lines mean the same thing as the figures the system's own data screens show.
 */
@Composable
internal fun NetworkInfoTab(
    content: DeviceInfoContent<NetworkSpecs>,
    throughput: NetworkThroughputUiState,
    modifier: Modifier = Modifier,
) {
    when (content) {
        DeviceInfoContent.Loading -> DeviceInfoShimmer(
            rowCount = 7,
            modifier = modifier,
            showIllustration = false,
        )

        DeviceInfoContent.Unavailable -> DeviceInfoUnavailable(
            messageRes = R.string.device_info_unavailable,
            modifier = modifier,
        )

        is DeviceInfoContent.Ready -> DeviceInfoTabContent(
            rows = networkRows(content.value),
            modifier = modifier,
            header = { NetworkHeader(throughput = throughput) },
        )
    }
}

@Composable
private fun NetworkHeader(throughput: NetworkThroughputUiState) {
    val peak = maxOf(
        throughput.receivedSamples.maxOrNull() ?: 0L,
        throughput.sentSamples.maxOrNull() ?: 0L,
    )
    val ceiling = chartCeiling(peak)

    DeviceInfoLineChart(
        series = listOf(
            ChartSeries(
                values = throughput.receivedSamples.map { it.toFloat() },
                color = ReceiveColor,
            ),
            ChartSeries(
                values = throughput.sentSamples.map { it.toFloat() },
                color = SendColor,
            ),
        ),
        maxValue = ceiling.toFloat(),
        axisLabels = throughputAxisLabels(ceiling),
        modifier = Modifier.padding(horizontal = 10.dp),
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 40.dp, vertical = 18.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DeviceInfoStat(
            labelRes = R.string.device_info_receive,
            reading = throughputReading(throughput.receivedBytesPerSecond),
            iconRes = R.drawable.ic_network_receive,
        )

        DeviceInfoStatDivider()

        DeviceInfoStat(
            labelRes = R.string.device_info_send,
            reading = throughputReading(throughput.sentBytesPerSecond),
            iconRes = R.drawable.ic_network_send,
        )
    }
}

@Composable
private fun networkRows(specs: NetworkSpecs): List<DeviceInfoRowItem> = listOf(
    DeviceInfoRowItem(
        R.string.device_info_connection_status,
        if (specs.isConnected) {
            stringResource(R.string.device_info_connected)
        } else {
            stringResource(R.string.device_info_disconnected)
        },
    ),
    DeviceInfoRowItem(R.string.device_info_data_type, transportText(specs.transport)),
    DeviceInfoRowItem(
        R.string.device_info_network_type,
        // The Wi-Fi generation when the link reports one; otherwise the transport itself.
        wifiStandardText(specs.wifiStandard) ?: transportText(specs.transport),
    ),
    DeviceInfoRowItem(R.string.device_info_ip_address, specs.ipAddress),
    DeviceInfoRowItem(R.string.device_info_mac_address, specs.macAddress),
    DeviceInfoRowItem(R.string.device_info_ssid, specs.ssid),
    DeviceInfoRowItem(
        R.string.device_info_link_speed,
        specs.linkSpeedMbps?.let { stringResource(R.string.device_info_link_speed_mbps, it) },
    ),
)

/**
 * The three axis labels, all in one unit.
 *
 * The top of the scale picks the unit and the other two follow it. Formatting each on its
 * own — as the readouts beside the chart do — would put "1.05 Mbps" above "524 Kbps" and
 * leave the reader converting between them to see that one is half the other.
 */
private fun throughputAxisLabels(ceilingBytesPerSecond: Long): List<String> {
    val megabitsPerSecond = ceilingBytesPerSecond * BITS_PER_BYTE / BITS_PER_MEGABIT
    val inKilobits = megabitsPerSecond < 1.0

    val top = if (inKilobits) megabitsPerSecond * KILOBITS_PER_MEGABIT else megabitsPerSecond
    val unit = if (inKilobits) KILOBITS_UNIT else MEGABITS_UNIT
    val pattern = if (inKilobits) "%.0f" else "%.2f"

    return listOf(top, top / 2.0, 0.0).map { value ->
        "${String.format(Locale.getDefault(), pattern, value)} $unit"
    }
}

/**
 * A readable top of scale for the traffic seen so far.
 *
 * Rounded up to the next power of ten so the axis stops moving with every sample; an idle
 * link still gets [MINIMUM_CEILING_BYTES] of headroom rather than a flat scale of zero.
 */
private fun chartCeiling(peakBytesPerSecond: Long): Long {
    if (peakBytesPerSecond <= MINIMUM_CEILING_BYTES) return MINIMUM_CEILING_BYTES

    val magnitude = 10.0.pow(kotlin.math.floor(kotlin.math.log10(peakBytesPerSecond.toDouble())))
    return (kotlin.math.ceil(peakBytesPerSecond / magnitude) * magnitude).toLong()
}

/** 128 KB/s — around a megabit, which keeps a quiet link's line off the floor. */
private const val MINIMUM_CEILING_BYTES = 128L * 1024L

private const val BITS_PER_BYTE = 8.0
private const val BITS_PER_MEGABIT = 1_000_000.0
private const val KILOBITS_PER_MEGABIT = 1_000.0
private const val KILOBITS_UNIT = "Kbps"
private const val MEGABITS_UNIT = "Mbps"
