package com.example.alldoccompose.domain.usecase

import com.example.alldoccompose.domain.models.DataUsageReport
import com.example.alldoccompose.domain.models.NetworkType
import com.example.alldoccompose.domain.models.UsagePeriod
import com.example.alldoccompose.domain.repo.DataUsageRepository

class GetDataUsageUseCase(
    private val repository: DataUsageRepository,
) {

    fun isUsageAccessGranted(): Boolean = repository.isUsageAccessGranted()

    suspend operator fun invoke(
        networkType: NetworkType,
        period: UsagePeriod,
    ): DataUsageReport = repository.getReport(networkType, period)
}
