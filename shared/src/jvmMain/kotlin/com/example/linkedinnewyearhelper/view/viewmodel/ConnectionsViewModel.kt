package com.example.linkedinnewyearhelper.view.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.linkedinnewyearhelper.data.ConnectionRepository
import com.example.linkedinnewyearhelper.data.models.Connection
import com.example.linkedinnewyearhelper.data.models.Language
import com.example.linkedinnewyearhelper.data.TemplateRepository
import com.example.linkedinnewyearhelper.data.copyBlockedReason
import com.example.linkedinnewyearhelper.data.fillMessage
import com.example.linkedinnewyearhelper.data.messaged
import com.example.linkedinnewyearhelper.data.messagedWithin
import com.example.linkedinnewyearhelper.data.pending
import com.example.linkedinnewyearhelper.view.uiState.ConnectionUiState
import com.example.linkedinnewyearhelper.view.uiState.ConnectionsView
import com.example.linkedinnewyearhelper.view.uiState.ConnectionsUiState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.Instant
import kotlin.time.Duration.Companion.milliseconds

const val COUNTDOWN_MILLIS = 3_000L

class ConnectionsViewModel(
    private val connections: ConnectionRepository,
    private val templates: TemplateRepository,
    scope: CoroutineScope = CoroutineScope(Dispatchers.Main.immediate + SupervisorJob()),
    private val clock: () -> Instant = Instant::now,
) : ViewModel(scope) {
    private data class Options(
        val view: ConnectionsView = ConnectionsView.Pending,
        val alphabetical: Boolean = true,
        /** Set by the user or a copy; null (or gone from the list) means the top row. */
        val focusedId: Int? = null,
    )

    private val options = MutableStateFlow(Options())
    private val countdowns = MutableStateFlow<Map<Int, Instant>>(emptyMap())
    private val jobs = mutableMapOf<Int, Job>()
    private val toCopy = Channel<String>(Channel.UNLIMITED)
    val copiedMessage: Flow<String> = toCopy.receiveAsFlow()
    private val toOpen = Channel<String>(Channel.UNLIMITED)
    val openedProfile: Flow<String> = toOpen.receiveAsFlow()

    // the send counter's windows slide with time, so recount every minute even when nothing changes
    private val minutes = flow { while (true) { emit(Unit); delay(60_000.milliseconds) } }

    val uiState: StateFlow<ConnectionsUiState> =
        combine(connections.connections, templates.templates, options, countdowns, minutes) { list, temps, opts, running, _ ->
            val now = clock()
            val messagedCount = list.count { it.messagedAt != null }
            val shown = when (opts.view) {
                ConnectionsView.Pending -> pending(list, opts.alphabetical)
                ConnectionsView.Messaged -> messaged(list)
            }
            ConnectionsUiState(
                view = opts.view,
                alphabetical = opts.alphabetical,
                shown = shown.map { c ->
                    ConnectionUiState(
                        connection = c,
                        countdownStarted = running[c.id],
                        copyBlockedReasons = buildMap {
                            for (t in temps) for (lang in Language.entries)
                                copyBlockedReason(c, t, lang)?.let { put(t.name to lang, it) }
                        },
                    )
                },
                focusedId = if (opts.view == ConnectionsView.Messaged) null
                else opts.focusedId?.takeIf { id -> shown.any { it.id == id } } ?: shown.firstOrNull()?.id,
                pendingCount = list.size - messagedCount,
                messagedCount = messagedCount,
                templateNames = temps.map { it.name },
                sentLastDay = messagedWithin(list, Duration.ofHours(24), now),
                sentLastWeek = messagedWithin(list, Duration.ofDays(7), now),
            )
        }.stateIn(viewModelScope, SharingStarted.Eagerly, ConnectionsUiState())

    init {
        viewModelScope.launch {
            connections.resets.collect {
                cancelAllCountdowns()
                focusOn(null) // ids point at other Connections after an Import
            }
        }
    }

    fun focus(connection: Connection) = focusOn(connection.id)

    /** ↑ / ↓ move the focused Connection one row, stopping at the first and last row. */
    fun moveFocus(by: Int) {
        val ids = shownIds()
        val at = ids.indexOf(uiState.value.focusedId)
        if (at >= 0) focusOn(ids[(at + by).coerceIn(ids.indices)])
    }

    private fun focusOn(id: Int?) = options.update { it.copy(focusedId = id) }

    private fun shownIds() = uiState.value.shown.map { it.connection.id }

    /** The row below [id] in the shown order, else the row above, else null (it is the only row). */
    private fun neighbour(id: Int): Int? {
        val ids = shownIds()
        val i = ids.indexOf(id)
        return if (i < 0) null else ids.getOrNull(i + 1) ?: ids.getOrNull(i - 1)
    }

    fun show(view: ConnectionsView) = options.update { it.copy(view = view) }

    fun sortAlphabetically(alphabetical: Boolean) = options.update { it.copy(alphabetical = alphabetical) }

    fun copyMessage(connection: Connection, template: String, language: Language) {
        val t = templates.templates.value.find { it.name == template } ?: return
        if (copyBlockedReason(connection, t, language) != null) return
        toCopy.trySend(fillMessage(t.versions.getValue(language), connection))
        startCountdown(connection.id, connection)
    }

    private fun startCountdown(id: Int, connection: Connection){
        if (connection.messagedAt == null && id !in jobs) {
            // the mark is only saved when the countdown ends, so quitting mid-countdown marks nothing
            jobs[id] = viewModelScope.launch {
                delay(COUNTDOWN_MILLIS.milliseconds)
                markMessaged(connection)
            }
            countdowns.update { it + (id to clock()) }
            // focus moves with the copy, so the end of the countdown moves nothing
            neighbour(id)?.let(::focusOn)
        }
    }

    fun openProfile(connection: Connection) {
        toOpen.trySend(connection.url)
    }

    fun cancelCountdown(connection: Connection) {
        stopCountdown(connection)
        focus(connection)
    }

    private fun stopCountdown(connection: Connection) {
        jobs.remove(connection.id)?.cancel()
        countdowns.update { it - connection.id }
    }

    fun markMessaged(connection: Connection) {
        if (uiState.value.focusedId == connection.id) focusOn(neighbour(connection.id))
        setMark(connection, clock())
    }

    fun markPending(connection: Connection) = setMark(connection, null)

    private fun setMark(connection: Connection, at: Instant?) {
        // a finishing countdown cancels its own job here: the save is launched apart so it still runs
        stopCountdown(connection)
        viewModelScope.launch { connections.setMessaged(connection, at) }
    }

    private fun cancelAllCountdowns() {
        jobs.values.forEach { it.cancel() }
        jobs.clear()
        countdowns.value = emptyMap()
    }
}
