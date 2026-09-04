package com.phone.cleaner.junk.remover.storage.boost.ui.firebaseRemote

import com.example.ads.AdsManager
import com.example.common.showLog
import com.google.firebase.Firebase
import com.google.firebase.remoteconfig.remoteConfig
import com.google.firebase.remoteconfig.remoteConfigSettings
import com.google.gson.Gson
import com.phone.cleaner.junk.remover.storage.boost.BuildConfig
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ads.onPlacementConfigChanged
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicBoolean

/**
 * How far Remote Config has got. The splash waits on this and on nothing else.
 *
 * The distinction that matters is [DefaultsOrPreviouslyActivatedApplied] versus the three terminal
 * states. On a returning install the first pass is a real answer - it is whatever the console said
 * last time this device fetched - so the splash can act on it immediately. On a first-ever install
 * the same state carries only the bundled defaults, which say "off" by construction, so acting on
 * it would mean the ad could never show on any first session however the console is set. Which of
 * the two a given start is, only [AppFirebaseRemote.hasEverActivatedRemoteConfig] knows.
 */
enum class RemoteConfigResolution {

    /** Nothing applied yet. */
    Pending,

    /** Pass 1: bundled defaults, or the values this device activated on an earlier run. */
    DefaultsOrPreviouslyActivatedApplied,

    /** Pass 2: the server answered and its payload was usable. */
    FetchResolved,

    /** Pass 2: the server answered, but the payload was missing or unparseable. Pass 1 stands. */
    FetchUnusable,

    /** Pass 2: the fetch failed - offline, throttled, or the backend refused. Pass 1 stands. */
    FetchFailed,
    ;

    /** True once no further wait can change the answer for this session. */
    val isTerminal: Boolean
        get() = this == FetchResolved || this == FetchUnusable || this == FetchFailed

    /**
     * Whether a caller may stop waiting.
     *
     * @param hasEverActivated whether this device has ever activated a fetched config - the
     *   difference between a first pass worth trusting and one that only echoes the bundled zeros.
     */
    fun isEnoughToDecide(hasEverActivated: Boolean): Boolean =
        if (hasEverActivated) this != Pending else isTerminal
}

/**
 * Firebase Remote Config, applied in two passes.
 *
 * Pass 1 runs off whatever is already on the device - the bundled `remote_config_defaults.xml`, or
 * the values a previous run activated - and happens without a network round trip. Pass 2 runs after
 * `fetchAndActivate`. The point of the split is that pass 1 is never lost: a failed or unusable
 * fetch leaves the config exactly as pass 1 set it rather than reverting to constructor zeros, so a
 * returning user on a bad connection keeps the configuration they had yesterday.
 *
 * Every apply notifies `:ads` through [onPlacementConfigChanged], because a placement that changes
 * format needs its warm-up re-evaluated - a placement switched on by pass 2 has to start preloading
 * from pass 2, not from the next app start.
 */
class AppFirebaseRemote(
    private val store: AdsRemoteConfigStore,
    private val adsManager: AdsManager,
) {

    private val remoteConfig = Firebase.remoteConfig
    private val gson = Gson()
    private val started = AtomicBoolean(false)

    private val _resolution = MutableStateFlow(RemoteConfigResolution.Pending)
    val resolution: StateFlow<RemoteConfigResolution> = _resolution.asStateFlow()

    /**
     * Whether this device has ever activated a fetched config.
     *
     * Read once, before the first `setDefaultsAsync`, because activating during this run would
     * otherwise make every session look like a returning one. `fetchTimeMillis` is `-1` until the
     * first successful fetch.
     */
    @Volatile
    var hasEverActivatedRemoteConfig: Boolean = false
        private set

    /**
     * Applies pass 1 and starts pass 2. Safe to call more than once; only the first call does work.
     *
     * Deliberately not gated on connectivity. Pass 1 needs no network and is the thing the splash
     * is waiting for on a returning install, so withholding it while offline would cost that user
     * their configuration for no benefit. An offline pass 2 simply fails and leaves pass 1 standing.
     */
    fun create() {
        if (!started.compareAndSet(false, true)) return

        hasEverActivatedRemoteConfig = remoteConfig.info.fetchTimeMillis > 0

        // Firebase throttles to one fetch per 12 hours by default, which in a debug build means a
        // console change is invisible for the rest of the day and the wiring looks broken.
        remoteConfig.setConfigSettingsAsync(
            remoteConfigSettings {
                minimumFetchIntervalInSeconds =
                    if (BuildConfig.DEBUG) 0L else RELEASE_MIN_FETCH_INTERVAL_SECONDS
            },
        )

        remoteConfig.setDefaultsAsync(R.xml.remote_config_defaults)
            .addOnCompleteListener {
                applyConfig(RemoteConfigResolution.DefaultsOrPreviouslyActivatedApplied)
                fetch()
            }
    }

    /**
     * Retries pass 2 after a failure - for example once connectivity comes back.
     *
     * Only ever runs when the fetch actually failed. A resolved or unusable outcome is the server's
     * answer for this session and re-asking would not improve it.
     */
    fun refreshIfFetchFailed() {
        if (_resolution.value != RemoteConfigResolution.FetchFailed) return
        fetch()
    }

    private fun fetch() {
        remoteConfig.fetchAndActivate()
            .addOnSuccessListener {
                val usable = applyConfig(RemoteConfigResolution.FetchResolved)
                if (!usable) {
                    // The payload was blank or malformed. Pass 1 is still in force; say so rather
                    // than pretending the server configured anything.
                    showLog("Ads remote config: fetch returned nothing usable, keeping pass 1")
                    _resolution.value = RemoteConfigResolution.FetchUnusable
                }
            }
            .addOnFailureListener { error ->
                showLog("Ads remote config: fetch failed (${error.message}), keeping pass 1")
                _resolution.value = RemoteConfigResolution.FetchFailed
            }
    }

    /**
     * Parses the console key and publishes it.
     *
     * @return true when the payload was usable. A false return leaves both the stored config and,
     *   for pass 2, the resolution untouched - the caller decides what an unusable payload means at
     *   that point in the sequence.
     */
    private fun applyConfig(target: RemoteConfigResolution): Boolean {
        val raw = remoteConfig.getString(ADS_CONFIG_KEY)
        val parsed = raw.takeIf { it.isNotBlank() }?.let { json ->
            runCatching { gson.fromJson(json, AdsRemoteConfig::class.java) }
                .onFailure { showLog("Ads remote config: could not parse '$ADS_CONFIG_KEY'") }
                .getOrNull()
        }

        if (parsed == null) {
            // Pass 1 must still release the splash even when the bundled defaults are broken;
            // the config simply stays at its safe, everything-off value.
            if (target == RemoteConfigResolution.DefaultsOrPreviouslyActivatedApplied) {
                _resolution.value = target
            }
            return false
        }

        store.update(parsed)
        _resolution.value = target
        onPlacementConfigChanged(adsManager)
        showLog("Ads remote config applied ($target): splash fullAd=${parsed.splashFullAd}")
        return true
    }

    companion object {
        /**
         * The console key. Must match the parameter name in the Firebase project exactly, and match
         * the key in `res/xml/remote_config_defaults.xml`.
         */
        const val ADS_CONFIG_KEY = "cleaner_ads_config"

        /** One hour in release: often enough to react to a console change, cheap enough to ship. */
        private const val RELEASE_MIN_FETCH_INTERVAL_SECONDS = 3600L
    }
}
