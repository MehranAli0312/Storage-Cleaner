package com.example.alldoccompose.domain.models

data class CleanJunkResult(
    val deletedCount: Int = 0,
    val failedCount: Int = 0,
    val freedBytes: Long = 0L,
)
