package com.phone.cleaner.junk.remover.storage.boost.ads

import com.phone.cleaner.junk.remover.storage.boost.BuildConfig
import com.phone.cleaner.junk.remover.storage.boost.ui.firebaseRemote.AdsRemoteConfigStore
import com.example.ads.AdFormat
import com.example.ads.AdPlacement
import com.example.ads.AdUnitProvider

internal class RemoteAdUnitProvider(
    private val store: AdsRemoteConfigStore,
    private val fallback: AdUnitProvider = AdUnitProvider.BuildConfigUnits,
) : AdUnitProvider {

    override fun adUnitId(format: AdFormat, placement: AdPlacement): String? {
        if (BuildConfig.DEBUG) return fallback.adUnitId(format, placement)
        return store.current.adUnits.unitFor(format, placement).ifBlank { null }
            ?: fallback.adUnitId(format, placement)
    }
}
