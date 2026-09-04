package com.phone.cleaner.junk.remover.storage.boost.ads

import android.content.Context
import android.content.ContextWrapper
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.lifecycleScope
import com.example.ads.AdPlacement
import com.example.ads.AdsManager
import com.example.ads.FullscreenAdStyle
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

/**
 * What a screen is allowed to know about ads.
 *
 * Three questions and one action, none of which mention a format, an ad unit, a Remote Config
 * value or the SDK. A screen asks whether its placement shows anything, whether it is ready yet,
 * and then hands over control with a continuation.
 */
class ScreenAds internal constructor(
    private val adsManager: AdsManager,
    private val activity: ComponentActivity?,
) {

    /** What this placement is configured to present, if anything. */
    fun styleFor(placement: AdPlacement): FullscreenAdStyle =
        adsManager.fullscreenStyleFor(placement)

    /**
     * Suspends until billing has answered, then reports whether this user may be shown ads at all.
     *
     * A caller that is about to wait for an ad has to know this first. Pro status starts
     * [com.example.ads.ProStatus.UNKNOWN], and treating that as "free" would make a subscriber wait
     * out the whole ad budget on a splash screen for an ad the gate was never going to present.
     */
    suspend fun awaitAdsAllowed(): Boolean =
        adsManager.proStatus.first { it.isResolved }.isEligibleForAds

    /**
     * Suspends until the module may actually request an ad - SDK initialised *and* consent
     * resolved in favour of ads.
     *
     * On a first launch this is the slowest link in the chain: the UMP round trip has to finish
     * before any preload can even start. Waiting on it explicitly is what lets the ad budget be
     * spent on the ad rather than on the consent flow that precedes it.
     */
    suspend fun awaitReady() {
        adsManager.isReady.first { it }
    }

    /**
     * Whether an ad for this placement could be shown right now. False for a placement that is
     * switched off, so a caller polling this never spins on something that will never arrive.
     */
    fun isAvailable(placement: AdPlacement): Boolean {
        val format = styleFor(placement).format ?: return false
        return adsManager.isAvailable(format, placement)
    }

    /**
     * Shows whatever [placement] is configured for, then runs [onDone].
     *
     * [onDone] runs exactly once on every path - placement off, pro user, billing still unresolved,
     * no Activity, nothing loaded, load failed, presentation failed, ad dismissed. That guarantee
     * is the entire point: a caller wires its navigation into [onDone] and stops having to reason
     * about whether an ad happened.
     *
     * When [continueWhenShown] is true, [onDone] fires as soon as the ad is visible (so the
     * underlying screen can leave before dismiss and never flash underneath). If nothing is shown,
     * [onDone] still runs once when the attempt settles - same single-call guarantee either way.
     *
     * The work runs on the Activity's lifecycle scope rather than the composition's, so navigating
     * away in [onDone] cannot cancel the coroutine that is about to call it.
     */
    fun fullscreen(
        placement: AdPlacement,
        continueWhenShown: Boolean = false,
        onDone: () -> Unit,
    ) {
        val activity = activity
        if (activity == null) {
            onDone()
            return
        }

        activity.lifecycleScope.launch {
            val done = AtomicBoolean(false)
            fun doneOnce() {
                if (!done.compareAndSet(false, true)) return
                // SDK show callbacks can arrive off the main thread; navigation must not.
                activity.runOnUiThread(onDone)
            }

            val onShown = if (continueWhenShown) ({ doneOnce() }) else null
            runCatching { adsManager.showFullscreen(activity, placement, onShown) }
            doneOnce()
        }
    }
}

/** Screen-scoped handle onto the ads module. */
@Composable
fun rememberScreenAds(): ScreenAds {
    val adsManager: AdsManager = koinInject()
    val context = LocalContext.current

    return remember(adsManager, context) {
        ScreenAds(adsManager, context.findComponentActivity())
    }
}

private tailrec fun Context.findComponentActivity(): ComponentActivity? = when (this) {
    is ComponentActivity -> this
    is ContextWrapper -> baseContext.findComponentActivity()
    else -> null
}
