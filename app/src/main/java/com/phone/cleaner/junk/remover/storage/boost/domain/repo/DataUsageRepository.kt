package com.phone.cleaner.junk.remover.storage.boost.domain.repo

import com.phone.cleaner.junk.remover.storage.boost.domain.models.DataUsageReport
import com.phone.cleaner.junk.remover.storage.boost.domain.models.NetworkType
import com.phone.cleaner.junk.remover.storage.boost.domain.models.UsagePeriod

interface DataUsageRepository {

    fun isUsageAccessGranted(): Boolean

    suspend fun getReport(networkType: NetworkType, period: UsagePeriod): DataUsageReport
}
