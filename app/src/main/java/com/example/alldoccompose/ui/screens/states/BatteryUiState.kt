package com.example.alldoccompose.ui.screens.states

data class BatteryUiState(
    val level: Int = 0,
    val health: String = "",
    val powerStatus: String = "",
    val temperature: Float = 0f,
    val voltage: String = "",
    val capacity: Int = 0
)