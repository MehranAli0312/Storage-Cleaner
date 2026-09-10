package com.phone.cleaner.junk.remover.storage.boost.ui.firebaseRemote

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AdsRemoteConfig(
    val splashScreen: SplashAdConfig? = null,
) {
    val splashFullAd: Int get() = splashScreen?.fullAd ?: OFF

    private companion object {
        const val OFF = 0
    }
}

data class SplashAdConfig(
    val fullAd: Int = 0,
)

class AdsRemoteConfigStore {

    private val _config = MutableStateFlow(AdsRemoteConfig())

    val config: StateFlow<AdsRemoteConfig> = _config.asStateFlow()

    val current: AdsRemoteConfig get() = _config.value

    fun update(config: AdsRemoteConfig) {
        _config.value = config
    }
}
