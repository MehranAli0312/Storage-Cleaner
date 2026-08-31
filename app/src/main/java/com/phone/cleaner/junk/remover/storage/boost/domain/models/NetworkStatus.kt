package com.phone.cleaner.junk.remover.storage.boost.domain.models

/** How the device is reaching the internet, when it is. */
enum class NetworkTransport {
    WIFI,
    CELLULAR,
    ETHERNET,
    VPN,
    OTHER,
}

/**
 * Why a speed test cannot start. Each case is something the user can act on, which is what
 * lets the UI say what is actually wrong instead of a single "no internet".
 */
enum class NetworkIssue {

    /** Airplane mode is on, so no transport can come up at all. */
    AIRPLANE_MODE,

    /** Nothing is connected — no Wi-Fi, no mobile data. */
    NO_NETWORK,

    /** A network is connected but the system could not reach the internet through it. */
    NO_INTERNET,

    /** Connected to a hotspot that wants a sign-in before it will route traffic. */
    CAPTIVE_PORTAL,
}

/**
 * Live connectivity, as reported by the platform rather than polled once.
 *
 * [Connected] carries the transport so the UI can warn about a metered link before the
 * test spends the user's data allowance.
 */
sealed interface NetworkStatus {

    data class Connected(
        val transport: NetworkTransport,
        val isMetered: Boolean,
    ) : NetworkStatus

    data class Unavailable(val issue: NetworkIssue) : NetworkStatus

    val isConnected: Boolean get() = this is Connected
}
