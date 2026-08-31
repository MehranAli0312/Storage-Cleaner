package com.phone.cleaner.junk.remover.storage.boost.upgrade

data class PlanPriceInfo(
    val amount: Double = 0.0,
    val currencyCode: String = "",
    val formattedPrice: String = "",
    val hasFreeTrial: Boolean = false,
    val trialPeriodDays: Int = 0,
) {
    val isAvailable: Boolean
        get() = amount > 0.0 || formattedPrice.isNotEmpty()

    fun weeklyEquivalent(): Double = amount / 52.0

    fun displayPrice(): String {
        if (formattedPrice.isNotEmpty()) return formattedPrice
        if (amount <= 0.0 || currencyCode.isEmpty()) return ""
        return "$currencyCode ${"%.2f".format(amount)}"
    }
}
