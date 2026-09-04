package com.example.ads.internal

import com.example.ads.AdFormat
import com.example.ads.AdPlacement
import com.example.ads.AdUnitProvider
import com.example.ads.BuildConfig

/**
 * The module's own [AdUnitProvider]: ad unit ids come from this module's build configuration and
 * from nowhere else.
 *
 * Units used to be read from Firebase Remote Config, which meant a server value - or a failed fetch -
 * could change or blank out which unit a format requested with at runtime. Ad units are a build
 * artifact, not a runtime setting, so they now live in `ads/build.gradle.kts` as
 * `buildConfigField`s: Google's official test units in debug, the production units in release.
 *
 * Remote Config still decides *whether* and *in what style* a placement shows an ad - see
 * `AdSlotStyleProvider` - but it can no longer influence *which unit* is requested.
 *
 * A blank field means "this format is not configured", which the module already treats as
 * "not eligible" rather than as an error.
 */
internal class BuildConfigAdUnitProvider : AdUnitProvider {

    override fun adUnitId(format: AdFormat, placement: AdPlacement): String? = when (format) {
        AdFormat.BANNER -> BuildConfig.AD_UNIT_BANNER
        AdFormat.NATIVE -> BuildConfig.AD_UNIT_NATIVE
        AdFormat.INTERSTITIAL -> BuildConfig.AD_UNIT_INTERSTITIAL
        AdFormat.REWARDED -> BuildConfig.AD_UNIT_REWARDED
        AdFormat.REWARDED_INTERSTITIAL -> BuildConfig.AD_UNIT_REWARDED_INTERSTITIAL
        AdFormat.APP_OPEN -> BuildConfig.AD_UNIT_APP_OPEN
    }.takeIf { it.isNotBlank() }
}
