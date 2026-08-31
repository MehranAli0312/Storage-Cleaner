package com.phone.cleaner.junk.remover.storage.boost.domain.usecase

import com.phone.cleaner.junk.remover.storage.boost.domain.models.DataUsageReport
import com.phone.cleaner.junk.remover.storage.boost.domain.models.NetworkType
import com.phone.cleaner.junk.remover.storage.boost.domain.models.UsagePeriod
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.DataUsageRepository

class GetDataUsageUseCase(
    private val repository: DataUsageRepository,
) {

    fun isUsageAccessGranted(): Boolean = repository.isUsageAccessGranted()

    suspend operator fun invoke(
        networkType: NetworkType,
        period: UsagePeriod,
    ): DataUsageReport = repository.getReport(networkType, period)
}
