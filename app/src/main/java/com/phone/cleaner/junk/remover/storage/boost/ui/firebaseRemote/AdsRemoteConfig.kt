package com.phone.cleaner.junk.remover.storage.boost.ui.firebaseRemote

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * The ad half of Remote Config, as this app models it.
 *
 * One console key holding one JSON object, and today that object carries exactly one number. It is
 * deliberately not a bag of every ad setting the project might ever want: a field here is a field
 * someone can switch on from the console, so a field only appears once the screen that honours it
 * exists.
 *
 * Every property is nullable and every read goes through an accessor that supplies the safe value.
 * Gson constructs these without running the constructor, so a key the console omits arrives as
 * `null` no matter what default is written here - reading `splashScreen!!.fullAd` would be a crash
 * waiting for the first malformed console edit.
 */
data class AdsRemoteConfig(
    val splashScreen: SplashAdConfig? = null,
) {
    /**
     * The splash placement's configured value on the [com.example.ads.AdRemoteStyles] full-screen
     * scale. `0` - off - whenever the console has not said otherwise.
     */
    val splashFullAd: Int get() = splashScreen?.fullAd ?: OFF

    private companion object {
        const val OFF = 0
    }
}

data class SplashAdConfig(
    /** `0` off, `1` interstitial, `2` app open. Interpreted only by `AdRemoteStyles.fullscreen`. */
    val fullAd: Int = 0,
)

/**
 * Holds the config that is currently in force.
 *
 * [AppFirebaseRemote] writes it - twice on a cold start, once per pass - and
 * [com.phone.cleaner.junk.remover.storage.boost.ads.AppAdSlotStyleProvider] reads it. Keeping it
 * behind a store rather than a global `var` is what lets the style provider be constructed by Koin
 * and lets a test drive placement resolution without Firebase.
 */
class AdsRemoteConfigStore {

    private val _config = MutableStateFlow(AdsRemoteConfig())

    val config: StateFlow<AdsRemoteConfig> = _config.asStateFlow()

    /** The value a style lookup should use right now. */
    val current: AdsRemoteConfig get() = _config.value

    fun update(config: AdsRemoteConfig) {
        _config.value = config
    }
}
