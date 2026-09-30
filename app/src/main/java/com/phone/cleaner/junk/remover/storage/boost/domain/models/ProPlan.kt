package com.phone.cleaner.junk.remover.storage.boost.domain.models

enum class ProPlan(
    val productId: String,
    val basePlanId: String? = null,
    val offerId: String? = null,
    val isSubscription: Boolean = true,
) {
    WEEKLY("weekly_package_sku", basePlanId = "week-trial"),
    WEEKLY_TRIAL("weekly_package_sku", basePlanId = "week-trial", offerId = "3d-trial"),
    YEARLY("annual_package_sku", basePlanId = "annual-package"),
    LIFETIME("lifetime_sku", isSubscription = false);

    companion object {
        val subscriptionProductIds: List<String>
            get() = entries.filter { it.isSubscription }.map { it.productId }.distinct()

        val oneTimeProductIds: List<String>
            get() = entries.filterNot { it.isSubscription }.map { it.productId }.distinct()
    }
}
