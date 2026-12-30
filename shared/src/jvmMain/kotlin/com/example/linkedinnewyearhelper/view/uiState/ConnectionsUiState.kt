package com.example.linkedinnewyearhelper.view.uiState

data class ConnectionsUiState(
    val messagedView: Boolean = false,
    val alphabetical: Boolean = true, // default on every launch
    val shown: List<ConnectionUiState> = emptyList(),
    val pendingCount: Int = 0,
    val messagedCount: Int = 0,
    val templateNames: List<String> = emptyList(),
    val sentLastDay: Int = 0,
    val sentLastWeek: Int = 0,
)
