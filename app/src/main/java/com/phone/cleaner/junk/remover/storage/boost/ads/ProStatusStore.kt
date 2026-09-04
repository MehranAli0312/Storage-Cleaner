package com.phone.cleaner.junk.remover.storage.boost.ads

import com.example.ads.ProStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * The app's single answer to "has this user paid to remove ads?", including the case where billing
 * has not replied yet.
 *
 * `MyApp.appPurchased` cannot serve this purpose: it is a `Boolean` that starts `false`, so for the
 * first few hundred milliseconds of a cold start it reports a paying user as free. That is exactly
 * the window the splash interstitial lives in, and an ad shown there is the one impression a
 * subscriber will ask for their money back over.
 *
 * So the third state is kept honestly. [ProStatus.UNKNOWN] holds until billing answers, and `:ads`
 * treats it as "prepare an ad, but do not present one".
 *
 * [resolve] is for a definitive answer from billing. [resolveUnknownAsFree] is for the failure
 * paths - billing unavailable, connection lost, query never delivered - where we have no answer and
 * must not leave the state pending forever. It never downgrades a user billing already called PRO.
 */
class ProStatusStore {

    private val _status = MutableStateFlow(ProStatus.UNKNOWN)

    /** Read by the `:ads` [com.example.ads.ProStatusProvider] binding. */
    val status: StateFlow<ProStatus> = _status.asStateFlow()

    /** A definitive answer from billing. */
    fun resolve(isPro: Boolean) {
        _status.value = if (isPro) ProStatus.PRO else ProStatus.FREE
    }

    /**
     * Closes an outstanding question that billing will not answer. A no-op once billing has
     * answered, so a dropped connection after a successful purchase check cannot turn a PRO user
     * back into a free one.
     */
    fun resolveUnknownAsFree() {
        if (_status.value == ProStatus.UNKNOWN) _status.value = ProStatus.FREE
    }
}
