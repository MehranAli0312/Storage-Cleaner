package com.phone.cleaner.junk.remover.storage.boost.ads

import com.example.ads.AdPlacement

/**
 * Every ad placement this app declares.
 *
 * Placements belong to the app, never to `:ads` - that is what keeps the module reusable. A
 * placement names *where* an ad appears; which format it serves is decided by
 * [AppAdSlotStyleProvider] from Remote Config, so adding a format is a console change rather than
 * a code change.
 *
 * Only the splash interstitial is wired today. Banners, native slots, app open and the other
 * full-screen placements are deliberately absent: `:ads` can serve them, but nothing in this app
 * asks for them yet, and an unused placement here would be a placement someone could switch on
 * from the console before the screen supporting it exists.
 */
val AdPlacement.Companion.SplashFullscreen: AdPlacement
    get() = AdPlacement("splash_fullscreen")
