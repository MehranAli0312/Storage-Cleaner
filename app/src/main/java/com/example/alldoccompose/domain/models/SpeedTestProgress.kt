package com.example.alldoccompose.domain.models

data class SpeedTestProgress(
    val phase: SpeedTestPhase,
    val currentSpeedMbps: Float = 0f,
    val downloadMbps: Float? = null,
    val uploadMbps: Float? = null,
)
