package com.example.linkedinnewyearhelper.view.uiState

/** Which list the Connections tab shows. */
enum class ConnectionsView { Pending, Messaged }

data class ConnectionsUiState(
    val view: ConnectionsView = ConnectionsView.Pending,
    val alphabetical: Boolean = true, // default on every launch
    val shown: List<ConnectionUiState> = emptyList(),
    val pendingCount: Int = 0,
    val messagedCount: Int = 0,
    val templateNames: List<String> = emptyList(),
    val sentLastDay: Int = 0,
    val sentLastWeek: Int = 0,
)
