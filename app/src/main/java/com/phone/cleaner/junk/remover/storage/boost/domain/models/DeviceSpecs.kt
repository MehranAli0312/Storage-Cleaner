package com.phone.cleaner.junk.remover.storage.boost.domain.models

/** What kind of radio the device carries, as the telephony stack classifies it. */
enum class PhoneType {
    NONE,
    GSM,
    CDMA,
    SIP,
    UNKNOWN,
}

/**
 * The device's own identity, as the platform reports it.
 *
 * Anything the platform declines to answer stays null rather than being guessed at, so the
 * screen can say the value is unavailable instead of showing a plausible-looking default.
 */
data class DeviceSpecs(
    val androidVersion: String?,
    val sdkInt: Int,
    val modelName: String?,
    val hardware: String?,
    val androidId: String?,
    val manufacturer: String?,
    val board: String?,
    val phoneType: PhoneType,
    /** Null when the platform is too old to answer, rather than a guess at "no". */
    val esimSupported: Boolean?,
    /** The transport the device is connected over; null when it is offline. */
    val networkTransport: NetworkTransport?,
)
