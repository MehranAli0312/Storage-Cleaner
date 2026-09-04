package com.example.ads

/**
 * Whether the user has paid to remove ads - including the case where we do not know yet.
 *
 * The third state matters. Billing resolves asynchronously, so for the first few hundred
 * milliseconds of a cold start there is no answer. Treating that gap as "free" is what makes a
 * paying user see an ad on app launch, which is the one ad impression that most reliably produces a
 * refund request and a one-star review.
 *
 * [UNKNOWN] is always transient: the app-side provider must resolve it on every billing outcome,
 * including every failure path, so a full-screen placement can never be blocked indefinitely.
 */
enum class ProStatus {

    /** Billing has not answered yet. Ads may be *prepared*, but no full-screen ad may be shown. */
    UNKNOWN,

    /** The user has paid. No ad is requested or shown. */
    PRO,

    /** The user has not paid. Ads are eligible. */
    FREE,
    ;

    /** True only for [FREE] - the one state in which showing a full-screen ad is safe. */
    val isEligibleForAds: Boolean get() = this == FREE

    /** True once billing has given an answer either way. */
    val isResolved: Boolean get() = this != UNKNOWN
}
