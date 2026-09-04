package com.example.ads

/** Outcome of a full-screen ad request. */
sealed interface AdResult {

    /** The ad was shown and the user dismissed it. */
    data object Shown : AdResult

    /**
     * A rewarded (or rewarded interstitial) ad was watched to completion and the reward was earned.
     * Only ever emitted when the SDK actually reports the reward for *this* presentation.
     */
    data class Rewarded(val type: String, val amount: Int) : AdResult

    /** Blocked by policy: pro user, no consent, offline, backgrounded, frequency cap, or disabled. */
    data object NotEligible : AdResult

    /** Eligible, but no ad was available in time. */
    data object NotAvailable : AdResult

    /** The ad was available but failed to present. */
    data class Failed(val message: String) : AdResult

    /** True when the ad actually reached the user. */
    val wasShown: Boolean get() = this is Shown || this is Rewarded

    /** True only when a genuine reward was earned during this presentation. */
    val wasRewarded: Boolean get() = this is Rewarded
}

/** Outcome of the UMP consent flow. */
sealed interface ConsentResult {

    /** Consent resolved (or was not required); ads may be requested. */
    data object CanRequestAds : ConsentResult

    /** The user declined, or consent is still required. Ads must not be requested. */
    data object CannotRequestAds : ConsentResult

    data class Error(val message: String) : ConsentResult
}
