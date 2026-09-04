package com.example.ads

import kotlinx.coroutines.flow.StateFlow

/**
 * Supplies ad unit ids.
 *
 * This module binds its own implementation - `BuildConfigAdUnitProvider`, backed by the
 * `buildConfigField`s in `ads/build.gradle.kts` - and a consuming app is not expected to override
 * it. Ad units are a build artifact, not a runtime setting: sourcing them from a server (this
 * project used to read them from Firebase Remote Config) means a bad or missing fetch can change
 * or blank out which unit a format requests with, and that is not something Remote Config should
 * be able to do. Remote Config decides placement style; the build decides ad units.
 *
 * Return `null` or a blank string to disable a format entirely; the module treats that as
 * "not eligible" rather than as an error.
 */
fun interface AdUnitProvider {
    fun adUnitId(format: AdFormat, placement: AdPlacement): String?
}

/**
 * Tells the module whether the user has paid to remove ads. Every request and every full-screen
 * presentation is gated on this in one place.
 *
 * Emit [ProStatus.UNKNOWN] until billing has actually answered - do not default to
 * [ProStatus.FREE]. The module will still *prepare* ads while the answer is outstanding, but it
 * will not *show* a full-screen ad, so a paying user cannot be shown one during the window before
 * billing connects.
 *
 * Resolve [ProStatus.UNKNOWN] on every outcome, failures included (billing unavailable, connection
 * lost, query failed), or full-screen ads stay blocked for that session.
 */
fun interface ProStatusProvider {
    fun proStatus(): StateFlow<ProStatus>
}

/**
 * Resolves what a placement should render. This is the seam Remote Config plugs into: the app can
 * return a different [AdSlotStyle] or [FullscreenAdStyle] per placement at runtime and no screen
 * has to change.
 *
 * Implementations map their own config integers with [AdRemoteStyles], so every Remote Config
 * number in the project is interpreted in exactly one place.
 *
 * A caller may still override the resolved style by passing one explicitly to `AdsSlot`,
 * `AdsBanner` or `AdsNative`.
 */
interface AdSlotStyleProvider {

    /** What an inline slot placement should render. */
    fun styleFor(placement: AdPlacement): AdSlotStyle

    /**
     * What a full-screen placement should present. Defaults to [FullscreenAdStyle.Hidden] so an app
     * that only uses inline slots need not implement it.
     */
    fun fullscreenStyleFor(placement: AdPlacement): FullscreenAdStyle = FullscreenAdStyle.Hidden
}
