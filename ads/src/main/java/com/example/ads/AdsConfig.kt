package com.example.ads

/**
 * Everything this module needs to know about the host app. Supply one instance through Koin.
 *
 * @param admobAppId the AdMob application id, e.g. `ca-app-pub-XXXX~YYYY`. Must match the
 *   `com.google.android.gms.ads.APPLICATION_ID` meta-data in the app manifest.
 * @param isDebugBuild pass your app's `BuildConfig.DEBUG`. Used for logging defaults only - which
 *   ad unit a build requests with is decided entirely by `ads/build.gradle.kts`.
 * @param testDeviceIds device hashes that should always receive test ads, including in release
 *   builds. Read them from logcat the first time the SDK requests an ad.
 * @param preloadBufferSize how many full-screen ads to keep warm per ad unit. Google caps the app
 *   at 6 preloaded ads across all formats.
 * @param interstitialFrequency show an interstitial on every Nth eligible request. `1` shows one
 *   whenever an ad is available, which matches the behaviour before the Next-Gen migration.
 * @param minIntervalBetweenFullScreenAdsMs a floor on the gap between two full-screen ads. Guards
 *   against the Play "disruptive ads" policy. `0` disables the check.
 * @param enableLogging verbose ad logging; defaults to [isDebugBuild].
 */
data class AdsConfig(
    val admobAppId: String,
    val isDebugBuild: Boolean,
    val testDeviceIds: List<String> = emptyList(),
    val preloadBufferSize: Int = 2,
    val interstitialFrequency: Int = 1,
    val minIntervalBetweenFullScreenAdsMs: Long = 0L,
    val enableLogging: Boolean = isDebugBuild,
)
