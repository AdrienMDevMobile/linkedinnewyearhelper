package com.example.linkedinnewyearhelper.view.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.linkedinnewyearhelper.data.Clipboard
import com.example.linkedinnewyearhelper.data.ConnectionRepository
import com.example.linkedinnewyearhelper.data.models.Connection
import com.example.linkedinnewyearhelper.data.models.Language
import com.example.linkedinnewyearhelper.data.models.MessageTemplate
import com.example.linkedinnewyearhelper.data.TemplateRepository
import com.example.linkedinnewyearhelper.data.copyBlockedReason
import com.example.linkedinnewyearhelper.data.fillMessage
import com.example.linkedinnewyearhelper.data.messaged
import com.example.linkedinnewyearhelper.data.messagedWithin
import com.example.linkedinnewyearhelper.data.pending
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.Instant

/** How long after a copy a Pending Connection is marked Messaged, unless cancelled. */
const val COUNTDOWN_MILLIS = 3_000L

data class ConnectionsUiState(
    val messagedView: Boolean = false,
    val alphabetical: Boolean = true, // default on every launch
    /** The Connections of the current view, in display order. */
    val shown: List<Connection> = emptyList(),
    val pendingCount: Int = 0,
    val messagedCount: Int = 0,
    val templates: List<MessageTemplate> = emptyList(),
    /** Running Messaged countdowns: Connection id to when it started. */
    val countdowns: Map<Int, Instant> = emptyMap(),
    val sentLastDay: Int = 0,
    val sentLastWeek: Int = 0,
)

class ConnectionsViewModel(
    private val connections: ConnectionRepository,
    templates: TemplateRepository,
    private val clipboard: Clipboard,
    scope: CoroutineScope = CoroutineScope(Dispatchers.Main.immediate + SupervisorJob()),
    private val clock: () -> Instant = Instant::now,
) : ViewModel(scope) {
    private data class Options(val messagedView: Boolean = false, val alphabetical: Boolean = true)

    private val options = MutableStateFlow(Options())
    private val countdowns = MutableStateFlow<Map<Int, Instant>>(emptyMap())
    private val jobs = mutableMapOf<Int, Job>()

    // the send counter's windows slide with time, so recount every minute even when nothing changes
    private val minutes = flow { while (true) { emit(Unit); delay(60_000) } }

    val uiState: StateFlow<ConnectionsUiState> =
        combine(connections.connections, templates.templates, options, countdowns, minutes) { list, temps, opts, running, _ ->
            val now = clock()
            val messagedCount = list.count { it.messagedAt != null }
            ConnectionsUiState(
                messagedView = opts.messagedView,
                alphabetical = opts.alphabetical,
                shown = if (opts.messagedView) messaged(list) else pending(list, opts.alphabetical),
                pendingCount = list.size - messagedCount,
                messagedCount = messagedCount,
                templates = temps,
                countdowns = running,
                sentLastDay = messagedWithin(list, Duration.ofHours(24), now),
                sentLastWeek = messagedWithin(list, Duration.ofDays(7), now),
            )
        }.stateIn(viewModelScope, SharingStarted.Eagerly, ConnectionsUiState())

    init {
        viewModelScope.launch { connections.resets.collect { cancelAllCountdowns() } }
    }

    fun showMessaged(messaged: Boolean) = options.update { it.copy(messagedView = messaged) }

    fun sortAlphabetically(alphabetical: Boolean) = options.update { it.copy(alphabetical = alphabetical) }

    /** Why [connection]'s Message can't be copied with this Language Version, or null if it can. */
    fun blockedReason(connection: Connection, template: MessageTemplate, language: Language): String? =
        copyBlockedReason(connection, template, language)

    /** Puts [connection]'s Message on the clipboard and, if Pending, starts its Messaged countdown. Does nothing if blocked. */
    fun copy(connection: Connection, template: MessageTemplate, language: Language) {
        if (blockedReason(connection, template, language) != null) return
        clipboard.put(fillMessage(template.versions.getValue(language), connection))
        val id = connection.id
        if (connection.messagedAt == null && id !in jobs) {
            // the mark is only saved when the countdown ends, so quitting mid-countdown marks nothing
            jobs[id] = viewModelScope.launch {
                delay(COUNTDOWN_MILLIS)
                markMessaged(connection)
            }
            countdowns.update { it + (id to clock()) }
        }
    }

    fun cancelCountdown(connection: Connection) {
        jobs.remove(connection.id)?.cancel()
        countdowns.update { it - connection.id }
    }

    /** Marks [connection] Messaged now; also ends any running countdown for it. */
    fun markMessaged(connection: Connection) = setMark(connection, clock())

    /** Clears [connection]'s Messaged mark: it is Pending again. */
    fun markPending(connection: Connection) = setMark(connection, null)

    private fun setMark(connection: Connection, at: Instant?) {
        // a finishing countdown cancels its own job here: the save is launched apart so it still runs
        cancelCountdown(connection)
        viewModelScope.launch { connections.setMessaged(connection, at) }
    }

    private fun cancelAllCountdowns() {
        jobs.values.forEach { it.cancel() }
        jobs.clear()
        countdowns.value = emptyMap()
    }
}
