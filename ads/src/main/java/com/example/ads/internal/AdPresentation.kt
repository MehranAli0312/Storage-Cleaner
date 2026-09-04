package com.example.ads.internal

import com.example.ads.AdResult
import kotlinx.coroutines.CompletableDeferred

/**
 * One presentation of one full-screen ad, turning SDK callbacks into a single [AdResult].
 *
 * [FullScreenAdController.present] creates a fresh instance per call, so a reward earned on one
 * presentation can never leak into another - the old module kept `isGranted` as a field set to true
 * once and never reset, so a later cancelled/failed presentation could still report a stale reward.
 *
 * Callbacks may arrive on a background thread, so the reward is stored in a volatile field and the
 * result is handed back through a [CompletableDeferred], which is safe to complete from any thread.
 * [onDismissed] and [onFailed] each complete the deferred at most once; whichever the SDK calls
 * first wins, matching "reward emitted exactly once, only after genuine completion".
 *
 * Deliberately has no dependency on any GMA SDK type, so it is plain-JVM unit testable.
 */
internal class AdPresentation(private val onShownCallback: () -> Unit = {}) {

    private val completion = CompletableDeferred<AdResult>()

    @Volatile
    private var reward: AdResult.Rewarded? = null

    fun onShown() {
        onShownCallback()
    }

    fun onReward(type: String, amount: Int) {
        reward = AdResult.Rewarded(type, amount)
    }

    /** A dismiss with no prior [onReward] call reports [AdResult.Shown], never a reward. */
    fun onDismissed() {
        completion.complete(reward ?: AdResult.Shown)
    }

    fun onFailed(message: String) {
        completion.complete(AdResult.Failed(message))
    }

    suspend fun await(): AdResult = completion.await()
}
