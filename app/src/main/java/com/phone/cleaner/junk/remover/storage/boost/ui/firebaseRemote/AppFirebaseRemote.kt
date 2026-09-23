package com.phone.cleaner.junk.remover.storage.boost.ui.firebaseRemote

import com.example.ads.AdsManager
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

enum class RemoteConfigResolution {

    Pending,

    DefaultsOrPreviouslyActivatedApplied,

    FetchResolved,

    FetchUnusable,

    FetchFailed,
    ;

    val isTerminal: Boolean
        get() = this == FetchResolved || this == FetchUnusable || this == FetchFailed

    fun isEnoughToDecide(hasEverActivated: Boolean): Boolean =
        if (hasEverActivated) this != Pending else isTerminal
}

class AppFirebaseRemote(
    private val store: AdsRemoteConfigStore,
    private val adsManager: AdsManager,
) {

    private val remoteConfig = Firebase.remoteConfig
    private val gson = Gson()
    private val started = AtomicBoolean(false)

    private val _resolution = MutableStateFlow(RemoteConfigResolution.Pending)
    val resolution: StateFlow<RemoteConfigResolution> = _resolution.asStateFlow()

    private val _appUpdateConfig = MutableStateFlow(AppUpdateRemoteConfig())
    val appUpdateConfig: StateFlow<AppUpdateRemoteConfig> = _appUpdateConfig.asStateFlow()

    @Volatile
    var hasEverActivatedRemoteConfig: Boolean = false
        private set

    fun create() {
        if (!started.compareAndSet(false, true)) return

        hasEverActivatedRemoteConfig = remoteConfig.info.fetchTimeMillis > 0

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

    fun refreshIfFetchFailed() {
        if (_resolution.value != RemoteConfigResolution.FetchFailed) return
        fetch()
    }

    private fun fetch() {
        remoteConfig.fetchAndActivate()
            .addOnSuccessListener {
                val usable = applyConfig(RemoteConfigResolution.FetchResolved)
                if (!usable) {
                    _resolution.value = RemoteConfigResolution.FetchUnusable
                }
            }
            .addOnFailureListener {
                _resolution.value = RemoteConfigResolution.FetchFailed
            }
    }

    private fun applyAppUpdateConfig() {
        val raw = remoteConfig.getString(APP_UPDATE_CONFIG_KEY)
        val parsed = raw.takeIf { it.isNotBlank() }?.let { json ->
            runCatching { gson.fromJson(json, AppUpdateRemoteConfig::class.java) }.getOrNull()
        } ?: return
        _appUpdateConfig.value = parsed
    }

    private fun applyConfig(target: RemoteConfigResolution): Boolean {
        applyAppUpdateConfig()
        val raw = remoteConfig.getString(ADS_CONFIG_KEY)
        val parsed = raw.takeIf { it.isNotBlank() }?.let { json ->
            runCatching { gson.fromJson(json, AdsRemoteConfig::class.java) }.getOrNull()
        }

        if (parsed == null) {
            if (target == RemoteConfigResolution.DefaultsOrPreviouslyActivatedApplied) {
                _resolution.value = target
            }
            return false
        }

        store.update(parsed)
        _resolution.value = target
        onPlacementConfigChanged(adsManager)
        return true
    }

    companion object {
        const val ADS_CONFIG_KEY = "cleaner_ads_config"
        const val APP_UPDATE_CONFIG_KEY = "cleaner_app_update_config"

        private const val RELEASE_MIN_FETCH_INTERVAL_SECONDS = 3600L
    }
}
