package com.phone.cleaner.junk.remover.storage.boost.ads

/**
 * The splash's time budget.
 *
 * The shape that matters: there is **one** overall deadline, not a chain of per-step ones. The
 * earlier design gave Remote Config its own 2.5s and the ad its own 2.5s, which meant a first-ever
 * launch spent most of its budget waiting for config and then gave up on the ad after 2.5s - while
 * the ad was still loading. A first launch has to do consent, then Remote Config, then *start* the
 * preload, and each of those is a network round trip; no fixed per-step slice fits all three.
 *
 * So the wait is now state-driven: each step waits exactly as long as it actually takes, and
 * [MAX_TOTAL_WAIT_MS] caps the sum. The budget is only ever spent while an ad is genuinely still
 * coming - a pro user, an offline device, or a placement that is switched off exits immediately
 * instead of standing at a splash screen for something that was never going to appear.
 */
object SplashAdTiming {

    /**
     * The floor. Work that finishes sooner still holds the splash this long, so a warm start shows
     * the brand rather than flashing past it.
     */
    const val MIN_SPLASH_MS = 1000L

    /**
     * The ceiling on everything: consent, Remote Config, the preload starting and the ad arriving.
     *
     * Generous on purpose, because it is only reached by an online, non-pro user on a first launch
     * whose ad really is still on its way. Every hopeless case has already returned long before.
     */
    const val MAX_TOTAL_WAIT_MS = 8000L

    /**
     * How often to re-ask whether the ad has arrived. A cheap in-memory read, not a request.
     *
     * There is deliberately no separate ceiling on this last step. An earlier draft gave it its own
     * 4s and that turned out to be the binding constraint on a slow network: the gate would open at
     * ~2s, the poll would give up at ~6s, and the ad would arrive at 6.5s with 2s of the overall
     * budget still unspent. Nothing here can tell a slow fill from a no-fill anyway, so an extra
     * ceiling only ever gives up early. [MAX_TOTAL_WAIT_MS] is the single limit.
     */
    const val AD_READY_POLL_INTERVAL_MS = 100L

    /** How long the progress bar takes to run from wherever it is to full, once work is done. */
    const val PROGRESS_FINISH_MS = 220

    /**
     * Where the progress bar creeps to while work is outstanding.
     *
     * It must never reach 1f on its own. A bar sitting at 100% while the screen does nothing is the
     * app telling the user it has finished when it has not, and it is what made the old splash feel
     * frozen for the few hundred milliseconds before the ad appeared.
     */
    const val PROGRESS_CREEP_TARGET = 0.9f
}
