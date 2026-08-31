package com.phone.cleaner.junk.remover.storage.boost.domain.models

/**
 * One numbered step of the fix plan: a finding, and the single action recommended for it.
 *
 * A finding can carry several actions and the card for it shows them all; the plan picks the
 * first, so the numbered list stays one thing to do per step rather than a second menu.
 */
data class FixMyPhonePlanStep(
    val order: Int,
    val finding: FixMyPhoneFinding,
    val action: FixMyPhoneAction,
)
