package com.phone.cleaner.junk.remover.storage.boost.domain.models

enum class ProPlanType(val plan: ProPlan) {
    YEARLY(ProPlan.YEARLY),
    LIFETIME(ProPlan.LIFETIME);

    companion object {
        fun fromRemote(isAnnual: Boolean): ProPlanType = if (isAnnual) YEARLY else LIFETIME
    }
}
