package com.example.alldoccompose.domain.models

enum class SpeedTestPhase {
    IDLE,
    CONNECTING,
    TESTING_DOWNLOAD,
    TESTING_UPLOAD,
    COMPLETED,
    ERROR,
}
