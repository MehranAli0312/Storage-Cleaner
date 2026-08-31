package com.example.alldoccompose.domain.repo

import com.example.alldoccompose.domain.models.DataUsageReport
import com.example.alldoccompose.domain.models.NetworkType
import com.example.alldoccompose.domain.models.UsagePeriod

interface DataUsageRepository {

    /** Whether the platform will answer usage queries at all. */
    fun isUsageAccessGranted(): Boolean

    suspend fun getReport(networkType: NetworkType, period: UsagePeriod): DataUsageReport
}
