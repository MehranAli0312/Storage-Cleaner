package com.phone.cleaner.junk.remover.storage.boost.ui.firebaseRemote

import com.phone.cleaner.junk.remover.storage.boost.data.local.AppRemoteDataStore
import com.phone.cleaner.junk.remover.storage.boost.domain.models.ProPlan
import com.phone.cleaner.junk.remover.storage.boost.ui.firebaseRemote.AppFirebaseRemote.Companion.PREMIUM_ANNUAL_PLAN_KEY
import com.phone.cleaner.junk.remover.storage.boost.ui.firebaseRemote.AppFirebaseRemote.Companion.PREMIUM_CLOSE_DELAY_SECONDS_KEY
import com.phone.cleaner.junk.remover.storage.boost.ui.firebaseRemote.AppFirebaseRemote.Companion.PREMIUM_CLOSE_POSITION_KEY
import com.phone.cleaner.junk.remover.storage.boost.ui.firebaseRemote.AppFirebaseRemote.Companion.SHOW_ONBOARDING_SCREEN_KEY
import com.phone.cleaner.junk.remover.storage.boost.ui.firebaseRemote.AppFirebaseRemote.Companion.SPLASH_TO_PREMIUM_KEY
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AppRemoteConfig(
    val premiumCloseDelaySeconds: Long = DEFAULT_PREMIUM_CLOSE_DELAY_SECONDS,
    val premiumClosePosition: PremiumCloseButtonPosition = PremiumCloseButtonPosition.Right,
    val premiumAnnualPlan: Boolean = true,
    val showOnboardingScreen: Boolean = true,
    val splashToPremium: Boolean = false,
) {
    val premiumCloseDelay: Int
        get() = premiumCloseDelaySeconds.coerceIn(0L, MAX_PREMIUM_CLOSE_DELAY_SECONDS).toInt()

    val premiumDefaultPlan: ProPlan
        get() = ProPlan.fromRemote(premiumAnnualPlan)

    companion object {
        const val DEFAULT_PREMIUM_CLOSE_DELAY_SECONDS = 0L
        private const val MAX_PREMIUM_CLOSE_DELAY_SECONDS = 30L
    }
}

class AppRemoteConfigStore(
    private val dataStore: AppRemoteDataStore,
) {

    private val defaults = AppRemoteConfig()

    private val _config = MutableStateFlow(defaults)

    val config: StateFlow<AppRemoteConfig> = _config.asStateFlow()

    val current: AppRemoteConfig get() = _config.value

    suspend fun restore() {
        _config.value = AppRemoteConfig(
            premiumCloseDelaySeconds = dataStore.getLong(
                PREMIUM_CLOSE_DELAY_SECONDS_KEY,
                defaults.premiumCloseDelaySeconds,
            ),
            premiumClosePosition = PremiumCloseButtonPosition.fromRemote(
                dataStore.getLong(
                    PREMIUM_CLOSE_POSITION_KEY,
                    defaults.premiumClosePosition.remoteValue,
                ),
            ),
            premiumAnnualPlan = dataStore.getBoolean(
                PREMIUM_ANNUAL_PLAN_KEY,
                defaults.premiumAnnualPlan,
            ),
            showOnboardingScreen = dataStore.getBoolean(
                SHOW_ONBOARDING_SCREEN_KEY,
                defaults.showOnboardingScreen,
            ),
            splashToPremium = dataStore.getBoolean(
                SPLASH_TO_PREMIUM_KEY,
                defaults.splashToPremium,
            ),
        )
    }

    suspend fun update(config: AppRemoteConfig) {
        _config.value = config
        dataStore.putLong(PREMIUM_CLOSE_DELAY_SECONDS_KEY, config.premiumCloseDelaySeconds)
        dataStore.putLong(PREMIUM_CLOSE_POSITION_KEY, config.premiumClosePosition.remoteValue)
        dataStore.putBoolean(PREMIUM_ANNUAL_PLAN_KEY, config.premiumAnnualPlan)
        dataStore.putBoolean(SHOW_ONBOARDING_SCREEN_KEY, config.showOnboardingScreen)
        dataStore.putBoolean(SPLASH_TO_PREMIUM_KEY, config.splashToPremium)
    }
}
