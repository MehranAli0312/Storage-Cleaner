package com.phone.cleaner.junk.remover.storage.boost.domain.repo

import com.phone.cleaner.junk.remover.storage.boost.domain.models.DataUsageReport
import com.phone.cleaner.junk.remover.storage.boost.domain.models.NetworkType
import com.phone.cleaner.junk.remover.storage.boost.domain.models.UsagePeriod

interface DataUsageRepository {

    /** Whether the platform will answer usage queries at all. */
    fun isUsageAccessGranted(): Boolean

    suspend fun getReport(networkType: NetworkType, period: UsagePeriod): DataUsageReport
}
