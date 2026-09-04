package com.example.ads

/**
 * Identifies *where* an ad is shown. Placements are defined by the consuming app, never by this
 * module, which is what keeps [com.example.ads] reusable across projects.
 *
 * Declare them as extension properties on the companion so call sites read naturally:
 * ```
 * val AdPlacement.Companion.Home: AdPlacement get() = AdPlacement("home")
 *
 * AdsSlot(placement = AdPlacement.Home)
 * ```
 *
 * A placement says nothing about which ad format or visual design is used - that is resolved by
 * [AdSlotStyleProvider], so the same screen can serve a banner today and a native ad tomorrow
 * without touching the screen's code.
 */
@JvmInline
value class AdPlacement(val id: String) {
    companion object {
        /** Fallback placement for full-screen formats that are not placement-specific. */
        val Default: AdPlacement = AdPlacement("default")
    }
}
