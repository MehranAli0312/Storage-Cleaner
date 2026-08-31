package com.phone.cleaner.junk.remover.storage.boost.ui.screens.deviceInfo.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.BatteryChargeStatus
import com.phone.cleaner.junk.remover.storage.boost.domain.models.BatteryHealth
import com.phone.cleaner.junk.remover.storage.boost.domain.models.NetworkTransport
import com.phone.cleaner.junk.remover.storage.boost.domain.models.PhoneType
import com.phone.cleaner.junk.remover.storage.boost.domain.models.WifiStandard
import com.phone.cleaner.junk.remover.storage.boost.util.SpeedDisplay
import com.phone.cleaner.junk.remover.storage.boost.util.toSpeedDisplay
import java.util.Locale

/**
 * Turns the platform's raw values into the strings the cards show.
 *
 * Every helper takes a nullable input and hands back null when there is nothing to show,
 * so a value the device would not report stays absent all the way to the row rather than
 * being rounded, defaulted or unit-suffixed into looking like a measurement.
 */

@Composable
@ReadOnlyComposable
private fun locale(): Locale = LocalConfiguration.current.locales[0]

/** "Supported" / "Not Supported", or nothing when the platform could not say. */
@Composable
internal fun supportedText(supported: Boolean?): String? = when (supported) {
    true -> stringResource(R.string.device_info_supported)
    false -> stringResource(R.string.device_info_not_supported)
    null -> null
}

/** "Yes" / "No", or nothing when the platform could not say. */
@Composable
internal fun yesNoText(value: Boolean?): String? = when (value) {
    true -> stringResource(R.string.device_info_yes)
    false -> stringResource(R.string.device_info_no)
    null -> null
}

@Composable
internal fun phoneTypeText(phoneType: PhoneType): String = when (phoneType) {
    PhoneType.NONE -> stringResource(R.string.device_info_phone_type_none)
    PhoneType.GSM -> stringResource(R.string.device_info_phone_type_gsm)
    PhoneType.CDMA -> stringResource(R.string.device_info_phone_type_cdma)
    PhoneType.SIP -> stringResource(R.string.device_info_phone_type_sip)
    PhoneType.UNKNOWN -> stringResource(R.string.device_info_unknown)
}

/** "2210 MHz". Kept in MHz across the card so the three frequency rows line up. */
@Composable
internal fun frequencyMhzText(frequencyKHz: Long?): String? {
    val kHz = frequencyKHz?.takeIf { it > 0L } ?: return null
    return stringResource(R.string.device_info_frequency_mhz, (kHz / KHZ_PER_MHZ).toString())
}

@Composable
internal fun percentText(percent: Int?): String? {
    val value = percent ?: return null
    return stringResource(R.string.device_info_percent, value)
}

@Composable
internal fun batteryStatusText(status: BatteryChargeStatus): String = when (status) {
    BatteryChargeStatus.CHARGING -> stringResource(R.string.device_info_battery_status_charging)
    BatteryChargeStatus.DISCHARGING ->
        stringResource(R.string.device_info_battery_status_discharging)

    BatteryChargeStatus.FULL -> stringResource(R.string.device_info_battery_status_full)
    BatteryChargeStatus.NOT_CHARGING ->
        stringResource(R.string.device_info_battery_status_not_charging)

    BatteryChargeStatus.UNKNOWN -> stringResource(R.string.device_info_unknown)
}

@Composable
internal fun batteryHealthText(health: BatteryHealth): String = when (health) {
    BatteryHealth.GOOD -> stringResource(R.string.device_info_battery_health_good)
    BatteryHealth.OVERHEAT -> stringResource(R.string.device_info_battery_health_overheat)
    BatteryHealth.DEAD -> stringResource(R.string.device_info_battery_health_dead)
    BatteryHealth.OVER_VOLTAGE ->
        stringResource(R.string.device_info_battery_health_over_voltage)

    BatteryHealth.COLD -> stringResource(R.string.device_info_battery_health_cold)
    BatteryHealth.FAILURE -> stringResource(R.string.device_info_battery_health_failure)
    BatteryHealth.UNKNOWN -> stringResource(R.string.device_info_unknown)
}

/** "35.9 °C". */
@Composable
internal fun temperatureText(celsius: Float?): String? {
    val value = celsius ?: return null
    return stringResource(
        R.string.device_info_temperature_celsius,
        String.format(locale(), "%.1f", value),
    )
}

/** "-238mA" — the sign is the platform's, and says which way the charge is moving. */
@Composable
internal fun currentText(microAmps: Int?): String? {
    val value = microAmps ?: return null
    return stringResource(R.string.device_info_current_ma, value / MICRO_AMPS_PER_MILLI_AMP)
}

/** "7.2 x 5.4 mm". */
@Composable
internal fun sensorSizeText(widthMm: Float?, heightMm: Float?): String? {
    if (widthMm == null || heightMm == null) return null
    return stringResource(
        R.string.device_info_sensor_size_mm,
        String.format(locale(), "%.1f", widthMm),
        String.format(locale(), "%.1f", heightMm),
    )
}

/** "f/1.8". */
@Composable
internal fun apertureText(aperture: Float?): String? {
    val value = aperture?.takeIf { it > 0f } ?: return null
    return stringResource(
        R.string.device_info_aperture_value,
        String.format(locale(), "%.1f", value),
    )
}

/** "5.4 mm", or "5.4, 2.2 mm" on a device that publishes more than one lens length. */
@Composable
internal fun focalLengthsText(focalLengthsMm: List<Float>): String? {
    if (focalLengthsMm.isEmpty()) return null

    val currentLocale = locale()
    val joined = focalLengthsMm.joinToString(", ") { length ->
        String.format(currentLocale, "%.1f", length)
    }
    return stringResource(R.string.device_info_focal_length_mm, joined)
}

/** "x8.0". */
@Composable
internal fun zoomText(maxDigitalZoom: Float?): String? {
    val value = maxDigitalZoom?.takeIf { it > 0f } ?: return null
    return stringResource(R.string.device_info_zoom_value, String.format(locale(), "%.1f", value))
}

/** "6.41 inches". */
@Composable
internal fun inchesText(inches: Float?): String? {
    val value = inches?.takeIf { it > 0f } ?: return null
    return stringResource(R.string.device_info_inches, String.format(locale(), "%.2f", value))
}

/** "60 Hz". */
@Composable
internal fun refreshRateText(hz: Float?): String? {
    val value = hz?.takeIf { it > 0f } ?: return null
    return stringResource(R.string.device_info_hz, String.format(locale(), "%.0f", value))
}

@Composable
internal fun wifiStandardText(standard: WifiStandard?): String? = when (standard) {
    WifiStandard.LEGACY -> stringResource(R.string.device_info_wifi_standard_legacy)
    WifiStandard.WIFI_4 -> stringResource(R.string.device_info_wifi_standard_4)
    WifiStandard.WIFI_5 -> stringResource(R.string.device_info_wifi_standard_5)
    WifiStandard.WIFI_6 -> stringResource(R.string.device_info_wifi_standard_6)
    WifiStandard.WIFI_7 -> stringResource(R.string.device_info_wifi_standard_7)
    WifiStandard.WIGIG -> stringResource(R.string.device_info_wifi_standard_wigig)
    null -> null
}

@Composable
internal fun transportText(transport: NetworkTransport?): String? = when (transport) {
    NetworkTransport.WIFI -> stringResource(R.string.device_info_transport_wifi)
    NetworkTransport.CELLULAR -> stringResource(R.string.device_info_transport_cellular)
    NetworkTransport.ETHERNET -> stringResource(R.string.device_info_transport_ethernet)
    NetworkTransport.VPN -> stringResource(R.string.device_info_transport_vpn)
    NetworkTransport.OTHER -> stringResource(R.string.device_info_transport_other)
    null -> null
}

/**
 * A clock speed split into its figure and its unit, for the headline stats.
 *
 * Reuses [SpeedDisplay] — the pair the speed test already renders this way — so the two
 * screens size their number and unit identically.
 */
@Composable
internal fun frequencyReading(frequencyKHz: Long?): SpeedDisplay? {
    val kHz = frequencyKHz?.takeIf { it > 0L } ?: return null
    val mHz = kHz / KHZ_PER_MHZ

    if (mHz < MHZ_PER_GHZ) {
        return SpeedDisplay(
            value = mHz.toString(),
            unit = stringResource(R.string.device_info_unit_mhz),
        )
    }

    return SpeedDisplay(
        value = String.format(locale(), "%.2f", mHz.toDouble() / MHZ_PER_GHZ),
        unit = stringResource(R.string.device_info_unit_ghz),
    )
}

/** CPU utilization as a headline figure; the unit sits in the number, so there is none. */
@Composable
internal fun utilizationReading(percent: Int?): SpeedDisplay? {
    val value = percent ?: return null
    return SpeedDisplay(
        value = stringResource(R.string.device_info_percent, value),
        unit = "",
    )
}

/**
 * A byte-per-second rate as the network readout shows it.
 *
 * Converted to bits first: link rates are quoted in bits, which is what makes "144 Mbps"
 * on the link speed row and the receive figure comparable.
 */
internal fun throughputReading(bytesPerSecond: Long): SpeedDisplay {
    val megabitsPerSecond = (bytesPerSecond * BITS_PER_BYTE).toFloat() / BITS_PER_MEGABIT
    return megabitsPerSecond.toSpeedDisplay()
}

private const val KHZ_PER_MHZ = 1_000L
private const val MHZ_PER_GHZ = 1_000L
private const val MICRO_AMPS_PER_MILLI_AMP = 1_000
private const val BITS_PER_BYTE = 8L
private const val BITS_PER_MEGABIT = 1_000_000f
