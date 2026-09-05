package com.phone.cleaner.junk.remover.storage.boost.domain.models

import com.phone.cleaner.junk.remover.storage.boost.upgrade.Constants

enum class ProPlan(
    val productId: String,
    val isSubscription: Boolean = true,
) {
    WEEKLY(Constants.WEEKLY_BASE_PLAN),
    WEEKLY_TRIAL(Constants.WEEKLY_BASE_PLAN),
    YEARLY(Constants.YEARLY_BASE_PLAN);

    companion object {
        val subscriptionProductIds: List<String>
            get() = Constants.skuList
    }
}
