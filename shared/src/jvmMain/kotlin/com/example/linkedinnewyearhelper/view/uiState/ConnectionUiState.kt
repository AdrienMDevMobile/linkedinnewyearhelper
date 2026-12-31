package com.example.linkedinnewyearhelper.view.uiState

import com.example.linkedinnewyearhelper.data.CopyBlocked
import com.example.linkedinnewyearhelper.data.models.Connection
import com.example.linkedinnewyearhelper.data.models.Language
import java.time.Instant

data class ConnectionUiState(
    val connection: Connection,
    val countdownStarted: Instant? = null,
    val copyBlockedReasons: Map<Pair<String, Language>, CopyBlocked> = emptyMap(),
)
