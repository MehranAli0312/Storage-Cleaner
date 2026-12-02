package com.phone.cleaner.junk.remover.storage.boost.ui.firebaseRemote

import com.google.firebase.Firebase
import com.google.firebase.remoteconfig.remoteConfig
import com.google.firebase.remoteconfig.remoteConfigSettings
import com.phone.cleaner.junk.remover.storage.boost.BuildConfig
import com.phone.cleaner.junk.remover.storage.boost.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

class AppFirebaseRemote(
    private val store: AppRemoteConfigStore,
) {

    private val remoteConfig = Firebase.remoteConfig
    private val started = AtomicBoolean(false)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _resolution = MutableStateFlow(RemoteConfigResolution.Pending)

    private val _appUpdateConfig = MutableStateFlow(AppUpdateRemoteConfig())
    val appUpdateConfig: StateFlow<AppUpdateRemoteConfig> = _appUpdateConfig.asStateFlow()

    fun create() {
        if (!started.compareAndSet(false, true)) return

        remoteConfig.setConfigSettingsAsync(
            remoteConfigSettings {
                minimumFetchIntervalInSeconds =
                    if (BuildConfig.DEBUG) 0L else RELEASE_MIN_FETCH_INTERVAL_SECONDS
            },
        )

        remoteConfig.setDefaultsAsync(R.xml.remote_config_defaults)
            .addOnCompleteListener {
                scope.launch {
                    store.restore()
                    _appUpdateConfig.value = readAppUpdateConfig()
                    publish(RemoteConfigResolution.DefaultsOrPreviouslyActivatedApplied)
                    fetch()
                }
            }
    }

    fun refreshIfFetchFailed() {
        if (_resolution.value != RemoteConfigResolution.FetchFailed) return
        fetch()
    }

    private fun fetch() {
        remoteConfig.fetchAndActivate()
            .addOnSuccessListener {
                scope.launch {
                    store.update(readRemoteConfig())
                    _appUpdateConfig.value = readAppUpdateConfig()
                    publish(RemoteConfigResolution.FetchResolved)
                }
            }
            .addOnFailureListener { _resolution.value = RemoteConfigResolution.FetchFailed }
    }

    private fun readRemoteConfig() = AppRemoteConfig(
        premiumCloseDelaySeconds = remoteConfig.getLong(PREMIUM_CLOSE_DELAY_SECONDS_KEY),
        premiumClosePosition = PremiumCloseButtonPosition.fromRemote(
            remoteConfig.getLong(PREMIUM_CLOSE_POSITION_KEY),
        ),
        premiumAnnualPlan = remoteConfig.getBoolean(PREMIUM_ANNUAL_PLAN_KEY),
        showOnboardingScreen = remoteConfig.getBoolean(SHOW_ONBOARDING_SCREEN_KEY),
        splashToPremium = remoteConfig.getBoolean(SPLASH_TO_PREMIUM_KEY),
    )

    private fun readAppUpdateConfig() = AppUpdateRemoteConfig(
        versionCode = remoteConfig.getLong(APP_UPDATE_VERSION_CODE_KEY),
        forceUpdate = remoteConfig.getBoolean(APP_UPDATE_FORCE_KEY),
    )

    private fun publish(target: RemoteConfigResolution) {
        _resolution.value = target
    }

    companion object {

        const val SHOW_ONBOARDING_SCREEN_KEY = "show_onboarding_screen"
        const val SPLASH_TO_PREMIUM_KEY = "splash_to_premium"

        const val PREMIUM_CLOSE_DELAY_SECONDS_KEY = "premium_close_delay_sec"
        const val PREMIUM_CLOSE_POSITION_KEY = "premium_close_position_key"
        const val PREMIUM_ANNUAL_PLAN_KEY = "premium_annual_plan_key"

        const val APP_UPDATE_VERSION_CODE_KEY = "app_update_version_code"
        const val APP_UPDATE_FORCE_KEY = "app_update_force"

        private const val RELEASE_MIN_FETCH_INTERVAL_SECONDS = 3600L
    }
}
