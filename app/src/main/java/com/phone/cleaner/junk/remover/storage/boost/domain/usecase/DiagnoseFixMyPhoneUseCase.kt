package com.phone.cleaner.junk.remover.storage.boost.domain.usecase

import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageMetric
import com.phone.cleaner.junk.remover.storage.boost.domain.models.BatteryChargeStatus
import com.phone.cleaner.junk.remover.storage.boost.domain.models.BatteryHealth
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneAction
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneActionTarget
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneApp
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneConfidence
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneDiagnosis
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneFinding
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneFindingId
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneMetric
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhonePlanStep
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneProblem
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneSnapshot
import com.phone.cleaner.junk.remover.storage.boost.domain.models.NetworkTransport
import com.phone.cleaner.junk.remover.storage.boost.domain.models.NetworkType
import com.phone.cleaner.junk.remover.storage.boost.domain.models.UsagePeriod
import com.phone.cleaner.junk.remover.storage.boost.util.usage.UsageDayFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.TimeUnit

/**
 * Turns a plain-language complaint into what the device can actually be asked about it.
 *
 * Everything here is rule-based and deterministic: one pass of readings, then a fixed set of
 * comparisons against them. No scan is started, nothing leaves the device, and no rule may
 * name a cause the readings do not support — a proxy stays [FixMyPhoneConfidence.POSSIBLE],
 * and a measurement Android will not give up at all becomes [FixMyPhoneConfidence.INFO]
 * rather than a guess.
 *
 * Every reading is borrowed from the use case that already owns it, and every recommended
 * action opens a feature the app already ships. This adds a diagnosis, not a tool.
 */
class DiagnoseFixMyPhoneUseCase(
    private val getDeviceInfoUseCase: GetDeviceInfoUseCase,
    private val getAppUsageUseCase: GetAppUsageUseCase,
    private val getDataUsageUseCase: GetDataUsageUseCase,
    private val getAppsUseCase: GetAppsUseCase,
    private val checkInternetConnectivityUseCase: CheckInternetConnectivityUseCase,
) {

    suspend operator fun invoke(problem: FixMyPhoneProblem): FixMyPhoneDiagnosis {
        val snapshot = snapshot(readsFor(problem))
        val findings = findingsFor(problem, snapshot).sortedBy { it.confidence.ordinal }

        return FixMyPhoneDiagnosis(
            problem = problem,
            snapshot = snapshot,
            findings = findings,
            plan = planOf(findings),
        )
    }

    /**
     * Re-reads only the metrics an action could have moved, for the after half of a
     * before/after comparison. Nothing else is touched, so returning from a clean does not
     * pay for a battery or usage read it will never show.
     */
    suspend fun measure(metrics: Set<FixMyPhoneMetric>): FixMyPhoneSnapshot =
        snapshot(metrics.flatMapTo(mutableSetOf()) { readsFor(it) })

    // region Readings

    /** One subject of the device, read only when a rule for the chosen problem needs it. */
    private enum class DeviceRead {
        STORAGE,
        BATTERY,
        DISPLAY,
        CPU_LOAD,
        NETWORK,
        RUNNING_APPS,
        INSTALLED_APPS,
        DAY_USAGE,
        MOBILE_DATA,
    }

    private fun readsFor(problem: FixMyPhoneProblem): Set<DeviceRead> = when (problem) {
        FixMyPhoneProblem.FEELS_SLOW -> setOf(
            DeviceRead.STORAGE,
            DeviceRead.RUNNING_APPS,
            DeviceRead.CPU_LOAD,
            DeviceRead.INSTALLED_APPS,
        )

        FixMyPhoneProblem.BATTERY_DRAINS -> setOf(
            DeviceRead.BATTERY,
            DeviceRead.DISPLAY,
            DeviceRead.RUNNING_APPS,
            DeviceRead.DAY_USAGE,
        )

        FixMyPhoneProblem.GETTING_HOT -> setOf(
            DeviceRead.BATTERY,
            DeviceRead.CPU_LOAD,
            DeviceRead.RUNNING_APPS,
            DeviceRead.DISPLAY,
        )

        FixMyPhoneProblem.SLOW_INTERNET -> setOf(DeviceRead.NETWORK)

        FixMyPhoneProblem.APP_KEEPS_CRASHING -> setOf(DeviceRead.STORAGE)

        FixMyPhoneProblem.APPS_OPEN_SLOWLY -> setOf(
            DeviceRead.STORAGE,
            DeviceRead.RUNNING_APPS,
            DeviceRead.CPU_LOAD,
        )

        FixMyPhoneProblem.TOO_MUCH_MOBILE_DATA -> setOf(DeviceRead.MOBILE_DATA)

        FixMyPhoneProblem.TOO_MANY_NOTIFICATIONS -> setOf(DeviceRead.DAY_USAGE)

        FixMyPhoneProblem.SOMETHING_ELSE -> setOf(
            DeviceRead.STORAGE,
            DeviceRead.BATTERY,
            DeviceRead.NETWORK,
            DeviceRead.RUNNING_APPS,
            DeviceRead.DISPLAY,
        )
    }

    private fun readsFor(metric: FixMyPhoneMetric): Set<DeviceRead> = when (metric) {
        FixMyPhoneMetric.FREE_STORAGE -> setOf(DeviceRead.STORAGE)

        FixMyPhoneMetric.BRIGHTNESS,
        FixMyPhoneMetric.SCREEN_TIMEOUT,
        -> setOf(DeviceRead.DISPLAY)

        FixMyPhoneMetric.RUNNING_APPS -> setOf(DeviceRead.RUNNING_APPS)
    }

    /**
     * Reads every requested subject at once.
     *
     * The subjects are independent and some are slow — the CPU needs two samples a second
     * apart before it can report utilization at all — so they run together and a diagnosis
     * costs roughly its slowest read rather than the sum of them.
     */
    private suspend fun snapshot(reads: Set<DeviceRead>): FixMyPhoneSnapshot = coroutineScope {
        val hasUsageAccess = getAppUsageUseCase.isUsageAccessGranted()
        val hasNotificationAccess = getAppUsageUseCase.isNotificationAccessGranted()

        val storage = read(reads, DeviceRead.STORAGE) { getDeviceInfoUseCase.storageSpecs() }
        val display = read(reads, DeviceRead.DISPLAY) { getDeviceInfoUseCase.displaySpecs() }
        val network = read(reads, DeviceRead.NETWORK) { getDeviceInfoUseCase.networkSpecs() }
        val internet = read(reads, DeviceRead.NETWORK) { checkInternetConnectivityUseCase() }

        // The battery broadcast is sticky, so a reading arrives as soon as the receiver is
        // registered. The timeout is only there so a device that never answers cannot hold
        // the whole diagnosis open.
        val battery = read(reads, DeviceRead.BATTERY) {
            withTimeoutOrNull(BATTERY_TIMEOUT_MS) { getDeviceInfoUseCase.batterySpecs().first() }
        }

        // The first load reading carries no utilization — that needs a delta against the one
        // before it — so the second is the first that can say anything.
        val processorLoad = read(reads, DeviceRead.CPU_LOAD) {
            withTimeoutOrNull(CPU_SAMPLE_TIMEOUT_MS) {
                getDeviceInfoUseCase.processorLoad().drop(1).first()
            }
        }

        val runningApps = read(reads, DeviceRead.RUNNING_APPS) {
            getAppsUseCase.getProcessManagerApps().installedApps.size
        }

        // Last-used timestamps come from the usage stats, so without that grant every app
        // looks equally untouched and the count would be meaningless rather than zero.
        val unusedApps = read(reads, DeviceRead.INSTALLED_APPS) {
            if (!hasUsageAccess) return@read null
            val cutoff = System.currentTimeMillis() - UNUSED_APP_AGE_MILLIS
            getAppsUseCase.getUserInstalledApps().count { it.lastUsedTimeMs in 1 until cutoff }
        }

        val dayUsage = read(reads, DeviceRead.DAY_USAGE) {
            if (!hasUsageAccess) return@read null
            getAppUsageUseCase.dayReport(
                UsageDayFactory.dayContaining(System.currentTimeMillis()),
            )
        }

        val mobileData = read(reads, DeviceRead.MOBILE_DATA) {
            if (!hasUsageAccess) return@read null
            getDataUsageUseCase(NetworkType.MOBILE, UsagePeriod.THIS_MONTH)
        }

        val batterySpecs = battery.await()
        val displaySpecs = display.await()
        val networkSpecs = network.await()
        val load = processorLoad.await()
        val report = dayUsage.await()
        val dataReport = mobileData.await()

        val topScreenTime = report?.appsRankedBy(AppUsageMetric.SCREEN_TIME)?.firstOrNull()
        val topNotifications = report?.appsRankedBy(AppUsageMetric.NOTIFICATIONS)?.firstOrNull()
        val topData = dataReport?.apps?.maxByOrNull { it.bytes }

        FixMyPhoneSnapshot(
            capturedAtMs = System.currentTimeMillis(),
            storage = storage.await(),
            batteryLevelPercent = batterySpecs?.levelPercent,
            batteryTemperatureCelsius = batterySpecs?.temperatureCelsius,
            batteryHealth = batterySpecs?.health,
            isCharging = batterySpecs?.status == BatteryChargeStatus.CHARGING,
            brightnessPercent = displaySpecs?.brightnessPercent,
            screenTimeoutMs = displaySpecs?.screenTimeoutMs,
            cpuUtilizationPercent = load?.utilizationPercent,
            hasInternet = internet.await(),
            networkTransport = networkSpecs?.transport,
            linkSpeedMbps = networkSpecs?.linkSpeedMbps,
            runningAppCount = runningApps.await(),
            unusedAppCount = unusedApps.await(),
            screenTimeMs = report?.totals?.measure?.screenTimeMs,
            topScreenTimeApp = topScreenTime?.let { FixMyPhoneApp(it.packageName, it.appName) },
            topScreenTimeMs = topScreenTime?.measure?.screenTimeMs,
            notificationCount = report?.totals?.measure?.notificationCount,
            topNotificationApp = topNotifications?.let {
                FixMyPhoneApp(it.packageName, it.appName)
            },
            topNotificationCount = topNotifications?.measure?.notificationCount,
            mobileDataTotalBytes = dataReport?.totalBytes,
            topMobileDataApp = topData?.let { FixMyPhoneApp(it.app.packageName, it.app.appName) },
            topMobileDataBytes = topData?.bytes,
            hasUsageAccess = hasUsageAccess,
            hasNotificationAccess = hasNotificationAccess,
        )
    }

    /**
     * Runs one reading if it was asked for, and reports a failure as "not measured".
     *
     * A device that refuses a value must not take the rest of the diagnosis down with it —
     * every rule already treats null as no evidence, which is the honest reading of a
     * platform that declined to answer.
     */
    private fun <T> CoroutineScope.read(
        reads: Set<DeviceRead>,
        subject: DeviceRead,
        block: suspend () -> T?,
    ): Deferred<T?> = async(Dispatchers.IO) {
        if (subject !in reads) return@async null
        try {
            block()
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Throwable) {
            null
        }
    }

    // endregion

    // region Rules

    private fun findingsFor(
        problem: FixMyPhoneProblem,
        snapshot: FixMyPhoneSnapshot,
    ): List<FixMyPhoneFinding> {
        val findings = when (problem) {
            FixMyPhoneProblem.FEELS_SLOW -> listOfNotNull(
                storageFinding(snapshot),
                runningAppsFinding(snapshot),
                processorLoadFinding(snapshot),
                unusedAppsFinding(snapshot),
                usageAccessFinding(snapshot),
            )

            FixMyPhoneProblem.BATTERY_DRAINS -> listOfNotNull(
                temperatureFinding(snapshot),
                brightnessFinding(snapshot),
                screenTimeoutFinding(snapshot),
                runningAppsFinding(snapshot),
                screenTimeAppFinding(snapshot),
                usageAccessFinding(snapshot),
            )

            FixMyPhoneProblem.GETTING_HOT -> listOfNotNull(
                temperatureFinding(snapshot),
                processorLoadFinding(snapshot),
                runningAppsFinding(snapshot),
                brightnessFinding(snapshot),
            )

            FixMyPhoneProblem.SLOW_INTERNET -> listOfNotNull(
                connectivityFinding(snapshot),
                wifiLinkFinding(snapshot),
                mobileTransportFinding(snapshot),
            )

            // Android hands an ordinary app no crash record for another app, so there is
            // nothing here to measure — only somewhere useful to send the user.
            FixMyPhoneProblem.APP_KEEPS_CRASHING -> listOfNotNull(
                crashesFinding(),
                storageFinding(snapshot),
            )

            // Launch time is not exposed either. Storage, background apps and CPU load are
            // all that can be offered, and only as proxies.
            FixMyPhoneProblem.APPS_OPEN_SLOWLY -> listOfNotNull(
                launchTimeFinding(),
                storageFinding(snapshot),
                runningAppsFinding(snapshot),
                processorLoadFinding(snapshot),
            )

            FixMyPhoneProblem.TOO_MUCH_MOBILE_DATA -> listOfNotNull(
                dataHeavyAppFinding(snapshot),
                mobileDataTotalFinding(snapshot),
                usageAccessFinding(snapshot),
            )

            FixMyPhoneProblem.TOO_MANY_NOTIFICATIONS -> listOfNotNull(
                notificationAccessFinding(snapshot),
                noisyAppFinding(snapshot),
                notificationVolumeFinding(snapshot),
                usageAccessFinding(snapshot),
            )

            FixMyPhoneProblem.SOMETHING_ELSE -> listOfNotNull(
                storageFinding(snapshot),
                temperatureFinding(snapshot),
                connectivityFinding(snapshot),
                runningAppsFinding(snapshot),
                brightnessFinding(snapshot),
            )
        }

        return findings.ifEmpty { listOf(nothingMeasuredFinding()) }
    }

    /**
     * The numbered plan: the findings that have something to do about them, most confident
     * first, each contributing its primary action.
     */
    private fun planOf(findings: List<FixMyPhoneFinding>): List<FixMyPhonePlanStep> = findings
        .mapNotNull { finding -> finding.actions.firstOrNull()?.let { finding to it } }
        .mapIndexed { index, (finding, action) ->
            FixMyPhonePlanStep(order = index + 1, finding = finding, action = action)
        }

    private fun storageFinding(snapshot: FixMyPhoneSnapshot): FixMyPhoneFinding? {
        val storage = snapshot.storage ?: return null
        if (storage.totalBytes <= 0L) return null

        val freePercent = storage.freePercent
        val critical = storage.availableBytes < LOW_STORAGE_BYTES ||
            (freePercent != null && freePercent < LOW_STORAGE_PERCENT)
        val tight = freePercent != null && freePercent < TIGHT_STORAGE_PERCENT

        if (!critical && !tight) return null

        return FixMyPhoneFinding(
            id = if (critical) {
                FixMyPhoneFindingId.LOW_STORAGE
            } else {
                FixMyPhoneFindingId.STORAGE_FILLING_UP
            },
            confidence = if (critical) {
                FixMyPhoneConfidence.HIGH
            } else {
                FixMyPhoneConfidence.POSSIBLE
            },
            bytes = storage.availableBytes,
            percent = freePercent,
            actions = listOf(
                FixMyPhoneAction(FixMyPhoneActionTarget.JUNK_CLEANER),
                FixMyPhoneAction(FixMyPhoneActionTarget.FILE_CLEANER),
                FixMyPhoneAction(FixMyPhoneActionTarget.COMPRESS_MEDIA),
            ),
        )
    }

    private fun temperatureFinding(snapshot: FixMyPhoneSnapshot): FixMyPhoneFinding? {
        val celsius = snapshot.batteryTemperatureCelsius
        val overheating = snapshot.batteryHealth == BatteryHealth.OVERHEAT

        if (overheating || (celsius != null && celsius >= HOT_CELSIUS)) {
            return FixMyPhoneFinding(
                id = FixMyPhoneFindingId.HIGH_BATTERY_TEMPERATURE,
                confidence = FixMyPhoneConfidence.HIGH,
                celsius = celsius,
                actions = listOf(
                    FixMyPhoneAction(FixMyPhoneActionTarget.PROCESS_MANAGER),
                    FixMyPhoneAction(FixMyPhoneActionTarget.BATTERY_MANAGER),
                    FixMyPhoneAction(FixMyPhoneActionTarget.BATTERY_USAGE),
                ),
            )
        }

        // Warm while charging is ordinary, so it is reported as context, never as a cause.
        if (celsius != null && celsius >= WARM_CELSIUS && snapshot.isCharging) {
            return FixMyPhoneFinding(
                id = FixMyPhoneFindingId.WARM_WHILE_CHARGING,
                confidence = FixMyPhoneConfidence.INFO,
                celsius = celsius,
            )
        }

        return null
    }

    private fun runningAppsFinding(snapshot: FixMyPhoneSnapshot): FixMyPhoneFinding? {
        val count = snapshot.runningAppCount ?: return null
        if (count < BUSY_APP_COUNT) return null

        return FixMyPhoneFinding(
            id = FixMyPhoneFindingId.MANY_RUNNING_APPS,
            confidence = FixMyPhoneConfidence.POSSIBLE,
            count = count,
            actions = listOf(FixMyPhoneAction(FixMyPhoneActionTarget.PROCESS_MANAGER)),
        )
    }

    /**
     * Utilization, when the kernel will report it.
     *
     * `/proc/stat` is closed to ordinary apps on most recent devices, so a null here is the
     * common case rather than a fault — and it is said plainly instead of skipped.
     */
    private fun processorLoadFinding(snapshot: FixMyPhoneSnapshot): FixMyPhoneFinding? {
        val utilization = snapshot.cpuUtilizationPercent ?: return FixMyPhoneFinding(
            id = FixMyPhoneFindingId.CPU_LOAD_UNAVAILABLE,
            confidence = FixMyPhoneConfidence.INFO,
        )

        if (utilization < HIGH_CPU_PERCENT) return null

        return FixMyPhoneFinding(
            id = FixMyPhoneFindingId.HIGH_CPU_LOAD,
            confidence = FixMyPhoneConfidence.POSSIBLE,
            percent = utilization,
            actions = listOf(
                FixMyPhoneAction(FixMyPhoneActionTarget.PROCESS_MANAGER),
            ),
        )
    }

    private fun brightnessFinding(snapshot: FixMyPhoneSnapshot): FixMyPhoneFinding? {
        val percent = snapshot.brightnessPercent ?: return null
        if (percent < HIGH_BRIGHTNESS_PERCENT) return null

        return FixMyPhoneFinding(
            id = FixMyPhoneFindingId.HIGH_BRIGHTNESS,
            confidence = FixMyPhoneConfidence.POSSIBLE,
            percent = percent,
            actions = listOf(FixMyPhoneAction(FixMyPhoneActionTarget.BATTERY_MANAGER)),
        )
    }

    private fun screenTimeoutFinding(snapshot: FixMyPhoneSnapshot): FixMyPhoneFinding? {
        val timeoutMs = snapshot.screenTimeoutMs ?: return null
        if (timeoutMs < LONG_SCREEN_TIMEOUT_MS) return null

        return FixMyPhoneFinding(
            id = FixMyPhoneFindingId.LONG_SCREEN_TIMEOUT,
            confidence = FixMyPhoneConfidence.POSSIBLE,
            durationMs = timeoutMs,
            actions = listOf(FixMyPhoneAction(FixMyPhoneActionTarget.BATTERY_MANAGER)),
        )
    }

    /**
     * The app that held the screen longest today.
     *
     * Screen time is not battery use, so this is offered as somewhere to look rather than as
     * the thing draining the battery.
     */
    private fun screenTimeAppFinding(snapshot: FixMyPhoneSnapshot): FixMyPhoneFinding? {
        val app = snapshot.topScreenTimeApp ?: return null
        val screenTimeMs = snapshot.topScreenTimeMs ?: return null
        if (screenTimeMs < HEAVY_SCREEN_TIME_MS) return null

        return FixMyPhoneFinding(
            id = FixMyPhoneFindingId.HEAVY_SCREEN_TIME_APP,
            confidence = FixMyPhoneConfidence.POSSIBLE,
            app = app,
            durationMs = screenTimeMs,
            actions = listOf(
                FixMyPhoneAction(FixMyPhoneActionTarget.BATTERY_USAGE),
                FixMyPhoneAction(FixMyPhoneActionTarget.APP_USAGE),
            ),
        )
    }

    private fun unusedAppsFinding(snapshot: FixMyPhoneSnapshot): FixMyPhoneFinding? {
        val count = snapshot.unusedAppCount ?: return null
        if (count < UNUSED_APP_COUNT) return null

        return FixMyPhoneFinding(
            id = FixMyPhoneFindingId.UNUSED_APPS,
            confidence = FixMyPhoneConfidence.POSSIBLE,
            count = count,
            actions = listOf(FixMyPhoneAction(FixMyPhoneActionTarget.APP_CLEANER)),
        )
    }

    private fun connectivityFinding(snapshot: FixMyPhoneSnapshot): FixMyPhoneFinding? {
        if (snapshot.hasInternet != false) return null

        return FixMyPhoneFinding(
            id = FixMyPhoneFindingId.NO_INTERNET,
            confidence = FixMyPhoneConfidence.HIGH,
            actions = listOf(
                FixMyPhoneAction(FixMyPhoneActionTarget.WIFI_SETTINGS),
                FixMyPhoneAction(FixMyPhoneActionTarget.INTERNET_SPEED_TEST),
            ),
        )
    }

    /**
     * A weak Wi-Fi link. This is the rate negotiated with the router, not the speed of the
     * connection behind it, so it caps what is possible without proving what is happening.
     */
    private fun wifiLinkFinding(snapshot: FixMyPhoneSnapshot): FixMyPhoneFinding? {
        if (snapshot.networkTransport != NetworkTransport.WIFI) return null
        val linkSpeed = snapshot.linkSpeedMbps ?: return null
        if (linkSpeed <= 0 || linkSpeed > SLOW_WIFI_MBPS) return null

        return FixMyPhoneFinding(
            id = FixMyPhoneFindingId.SLOW_WIFI_LINK,
            confidence = FixMyPhoneConfidence.POSSIBLE,
            count = linkSpeed,
            actions = listOf(
                FixMyPhoneAction(FixMyPhoneActionTarget.WIFI_SETTINGS),
                FixMyPhoneAction(FixMyPhoneActionTarget.INTERNET_SPEED_TEST),
            ),
        )
    }

    private fun mobileTransportFinding(snapshot: FixMyPhoneSnapshot): FixMyPhoneFinding? {
        if (snapshot.networkTransport != NetworkTransport.CELLULAR) return null

        return FixMyPhoneFinding(
            id = FixMyPhoneFindingId.ON_MOBILE_DATA,
            confidence = FixMyPhoneConfidence.INFO,
            actions = listOf(FixMyPhoneAction(FixMyPhoneActionTarget.INTERNET_SPEED_TEST)),
        )
    }

    /**
     * This month's mobile total. Whether it is "too much" depends on a plan the app knows
     * nothing about, so the number is reported and left at that.
     */
    private fun mobileDataTotalFinding(snapshot: FixMyPhoneSnapshot): FixMyPhoneFinding? {
        val totalBytes = snapshot.mobileDataTotalBytes ?: return null
        if (totalBytes <= 0L) return null

        return FixMyPhoneFinding(
            id = FixMyPhoneFindingId.HIGH_MOBILE_DATA,
            confidence = FixMyPhoneConfidence.INFO,
            bytes = totalBytes,
            actions = listOf(FixMyPhoneAction(FixMyPhoneActionTarget.DATA_USAGE)),
        )
    }

    private fun dataHeavyAppFinding(snapshot: FixMyPhoneSnapshot): FixMyPhoneFinding? {
        val app = snapshot.topMobileDataApp ?: return null
        val appBytes = snapshot.topMobileDataBytes ?: return null
        val totalBytes = snapshot.mobileDataTotalBytes ?: return null
        if (totalBytes <= 0L || appBytes <= 0L) return null

        val share = ((appBytes * 100.0) / totalBytes).toInt()
        if (share < DOMINANT_SHARE_PERCENT) return null

        return FixMyPhoneFinding(
            id = FixMyPhoneFindingId.DATA_HEAVY_APP,
            confidence = FixMyPhoneConfidence.POSSIBLE,
            app = app,
            bytes = appBytes,
            percent = share,
            actions = listOf(
                FixMyPhoneAction(FixMyPhoneActionTarget.APP_DATA_USAGE_SETTINGS, app),
                FixMyPhoneAction(FixMyPhoneActionTarget.DATA_USAGE),
            ),
        )
    }

    private fun notificationVolumeFinding(snapshot: FixMyPhoneSnapshot): FixMyPhoneFinding? {
        val count = snapshot.notificationCount ?: return null
        if (count < NOISY_NOTIFICATION_COUNT) return null

        return FixMyPhoneFinding(
            id = FixMyPhoneFindingId.MANY_NOTIFICATIONS,
            confidence = FixMyPhoneConfidence.POSSIBLE,
            count = count,
            actions = listOf(FixMyPhoneAction(FixMyPhoneActionTarget.APP_ACTIVITY)),
        )
    }

    private fun noisyAppFinding(snapshot: FixMyPhoneSnapshot): FixMyPhoneFinding? {
        val app = snapshot.topNotificationApp ?: return null
        val appCount = snapshot.topNotificationCount ?: return null
        val total = snapshot.notificationCount ?: return null
        if (total <= 0 || appCount < NOISY_APP_NOTIFICATION_COUNT) return null

        val share = ((appCount * 100.0) / total).toInt()
        if (share < DOMINANT_SHARE_PERCENT) return null

        return FixMyPhoneFinding(
            id = FixMyPhoneFindingId.NOISY_APP,
            confidence = FixMyPhoneConfidence.POSSIBLE,
            app = app,
            count = appCount,
            percent = share,
            actions = listOf(
                FixMyPhoneAction(FixMyPhoneActionTarget.APP_DETAILS_SETTINGS, app),
                FixMyPhoneAction(FixMyPhoneActionTarget.APP_ACTIVITY),
            ),
        )
    }

    /** Nothing is measured for a crash; the user is sent where a crashing app is dealt with. */
    private fun crashesFinding(): FixMyPhoneFinding = FixMyPhoneFinding(
        id = FixMyPhoneFindingId.CRASHES_NOT_MEASURABLE,
        confidence = FixMyPhoneConfidence.INFO,
        actions = listOf(FixMyPhoneAction(FixMyPhoneActionTarget.APP_CLEANER)),
    )

    private fun launchTimeFinding(): FixMyPhoneFinding = FixMyPhoneFinding(
        id = FixMyPhoneFindingId.LAUNCH_TIME_NOT_MEASURABLE,
        confidence = FixMyPhoneConfidence.INFO,
    )

    private fun usageAccessFinding(snapshot: FixMyPhoneSnapshot): FixMyPhoneFinding? {
        if (snapshot.hasUsageAccess) return null

        return FixMyPhoneFinding(
            id = FixMyPhoneFindingId.USAGE_ACCESS_MISSING,
            confidence = FixMyPhoneConfidence.INFO,
            actions = listOf(FixMyPhoneAction(FixMyPhoneActionTarget.GRANT_USAGE_ACCESS)),
        )
    }

    /**
     * Notification counts only start existing once the listener is enabled, so before that
     * there is no history to look back at — which is not the same as a quiet day.
     */
    private fun notificationAccessFinding(snapshot: FixMyPhoneSnapshot): FixMyPhoneFinding? {
        if (snapshot.hasNotificationAccess) return null

        return FixMyPhoneFinding(
            id = FixMyPhoneFindingId.NOTIFICATION_ACCESS_MISSING,
            confidence = FixMyPhoneConfidence.INFO,
            actions = listOf(FixMyPhoneAction(FixMyPhoneActionTarget.GRANT_NOTIFICATION_ACCESS)),
        )
    }

    /**
     * Nothing could be read at all, which in practice means Usage Access was never granted:
     * every other read either has its own fallback or reports a value. Granting it is the one
     * thing that turns this finding into a real diagnosis, and an action is also what keeps
     * the finding in the plan — one with none is dropped before the plan is built.
     */
    private fun nothingMeasuredFinding(): FixMyPhoneFinding = FixMyPhoneFinding(
        id = FixMyPhoneFindingId.NOTHING_MEASURED,
        confidence = FixMyPhoneConfidence.INFO,
        actions = listOf(FixMyPhoneAction(FixMyPhoneActionTarget.GRANT_USAGE_ACCESS)),
    )

    // endregion

    private companion object {

        /** Under a gigabyte free is where Android itself starts warning; so does this. */
        const val LOW_STORAGE_BYTES = 1024L * 1024L * 1024L
        const val LOW_STORAGE_PERCENT = 10
        const val TIGHT_STORAGE_PERCENT = 20

        /** The same threshold the Battery screen already treats as a high temperature. */
        const val HOT_CELSIUS = 40f
        const val WARM_CELSIUS = 37f

        const val BUSY_APP_COUNT = 10
        const val HIGH_CPU_PERCENT = 80
        const val HIGH_BRIGHTNESS_PERCENT = 70
        const val SLOW_WIFI_MBPS = 20
        const val DOMINANT_SHARE_PERCENT = 30
        const val NOISY_NOTIFICATION_COUNT = 80
        const val NOISY_APP_NOTIFICATION_COUNT = 25
        const val UNUSED_APP_COUNT = 5

        val LONG_SCREEN_TIMEOUT_MS: Long = TimeUnit.MINUTES.toMillis(5)
        val HEAVY_SCREEN_TIME_MS: Long = TimeUnit.HOURS.toMillis(3)
        val UNUSED_APP_AGE_MILLIS: Long = TimeUnit.DAYS.toMillis(30)

        const val BATTERY_TIMEOUT_MS = 2_000L

        /** Two samples a second apart, plus room for a device that paces itself. */
        const val CPU_SAMPLE_TIMEOUT_MS = 3_000L
    }
}
