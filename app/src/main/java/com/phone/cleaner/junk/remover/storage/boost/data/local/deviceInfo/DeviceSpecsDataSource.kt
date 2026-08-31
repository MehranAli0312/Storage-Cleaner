package com.phone.cleaner.junk.remover.storage.boost.data.local.deviceInfo

import android.content.Context
import android.os.Build
import android.provider.Settings
import android.telephony.TelephonyManager
import com.phone.cleaner.junk.remover.storage.boost.data.local.NetworkConnectivityChecker
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DeviceSpecs
import com.phone.cleaner.junk.remover.storage.boost.domain.models.NetworkStatus
import com.phone.cleaner.junk.remover.storage.boost.domain.models.PhoneType

/**
 * The device's identity, read from `Build`, `Settings.Secure` and the telephony stack.
 *
 * The network type is the transport the device is actually on, taken from
 * [NetworkConnectivityChecker] — the same source the speed test and Network tab read.
 * The radio *generation* (LTE, NR) is deliberately not read: `getDataNetworkType` is
 * guarded by `READ_PHONE_STATE`, a runtime permission this feature does not justify
 * asking the user for, and an ungranted read would leave the row permanently empty.
 */
class DeviceSpecsDataSource(
    private val context: Context,
    private val connectivityChecker: NetworkConnectivityChecker,
) {

    fun getDeviceSpecs(): DeviceSpecs {
        val telephonyManager = context.getSystemService(Context.TELEPHONY_SERVICE)
            as? TelephonyManager

        return DeviceSpecs(
            androidVersion = Build.VERSION.RELEASE?.takeIf { it.isNotBlank() },
            sdkInt = Build.VERSION.SDK_INT,
            modelName = Build.MODEL?.takeIf { it.isNotBlank() },
            hardware = Build.HARDWARE?.takeIf { it.isNotBlank() },
            androidId = androidId(),
            manufacturer = Build.MANUFACTURER?.takeIf { it.isNotBlank() },
            board = Build.BOARD?.takeIf { it.isNotBlank() },
            phoneType = telephonyManager.phoneType(),
            esimSupported = esimSupported(),
            networkTransport = (connectivityChecker.currentStatus() as? NetworkStatus.Connected)
                ?.transport,
        )
    }

    private fun androidId(): String? = runCatching {
        Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
    }.getOrNull()?.takeIf { it.isNotBlank() }

    /**
     * Whether the platform exposes an embedded SIM at all.
     *
     * `EuiccManager` only exists from API 28, so older devices genuinely cannot answer and
     * report null instead of claiming the hardware is absent.
     */
    private fun esimSupported(): Boolean? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return null

        return runCatching {
            val euiccManager = context.getSystemService(Context.EUICC_SERVICE)
                as? android.telephony.euicc.EuiccManager
            euiccManager?.isEnabled
        }.getOrNull()
    }

    private fun TelephonyManager?.phoneType(): PhoneType = when (this?.phoneType) {
        TelephonyManager.PHONE_TYPE_NONE -> PhoneType.NONE
        TelephonyManager.PHONE_TYPE_GSM -> PhoneType.GSM
        TelephonyManager.PHONE_TYPE_CDMA -> PhoneType.CDMA
        TelephonyManager.PHONE_TYPE_SIP -> PhoneType.SIP
        else -> PhoneType.UNKNOWN
    }
}
