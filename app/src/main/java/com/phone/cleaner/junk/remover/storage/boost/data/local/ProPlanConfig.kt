package com.phone.cleaner.junk.remover.storage.boost.data.local

import com.phone.cleaner.junk.remover.storage.boost.domain.models.ProPlan

class ProPlanConfig {

    val planType: ProPlan = ProPlan.YEARLY
    val freeTrialAvailable: Boolean = FREE_TRIAL_AVAILABLE_DEFAULT
    val freeTrialDays: Int = FREE_TRIAL_DAYS_DEFAULT

    companion object {
        private const val FREE_TRIAL_AVAILABLE_DEFAULT = true
        private const val FREE_TRIAL_DAYS_DEFAULT = 3
    }
}
