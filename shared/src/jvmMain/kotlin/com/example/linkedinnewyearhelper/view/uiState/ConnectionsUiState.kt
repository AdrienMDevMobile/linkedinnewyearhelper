package com.example.linkedinnewyearhelper.view.uiState

enum class ConnectionsView { Pending, Messaged }

data class ConnectionsUiState(
    val view: ConnectionsView = ConnectionsView.Pending,
    val alphabetical: Boolean = true, // default on every launch
    val shown: List<ConnectionUiState> = emptyList(),
    /** The focused Connection's id; always null in the Messaged view. */
    val focusedId: Int? = null,
    val pendingCount: Int = 0,
    val messagedCount: Int = 0,
    val templateNames: List<String> = emptyList(),
    val sentLastDay: Int = 0,
    val sentLastWeek: Int = 0,
)
