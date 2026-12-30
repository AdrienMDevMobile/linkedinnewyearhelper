package com.example.linkedinnewyearhelper.view.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.linkedinnewyearhelper.data.ConnectionRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

enum class Tab { TEMPLATES, CONNECTIONS }

data class Notice(val text: String, val isError: Boolean)

sealed interface ResetDialog {
    /** Reset button: replace with a new export, or clear the Messaged marks. */
    data object Choose : ResetDialog

    /** A file dropped while Connections exist: confirm replacing them. */
    data class Replace(val file: File) : ResetDialog
}

data class HelperUiState(
    val tab: Tab = Tab.CONNECTIONS,
    val notice: Notice? = null,
    val resetDialog: ResetDialog? = null,
    val connectionCount: Int = 0,
    val messagedCount: Int = 0,
)

/** Everything outside the tabs: tab choice, the notice banner, Import and Reset. */
class HelperViewModel(
    private val connections: ConnectionRepository,
    scope: CoroutineScope = CoroutineScope(Dispatchers.Main.immediate + SupervisorJob()),
) : ViewModel(scope) {
    private val local = MutableStateFlow(HelperUiState(notice = connections.loadError?.let { Notice(it, isError = true) }))

    val uiState: StateFlow<HelperUiState> = combine(local, connections.connections) { s, list ->
        s.copy(connectionCount = list.size, messagedCount = list.count { it.messagedAt != null })
    }.stateIn(viewModelScope, SharingStarted.Eagerly, local.value)

    fun selectTab(tab: Tab) = local.update { it.copy(tab = tab) }

    fun dismissNotice() = local.update { it.copy(notice = null) }

    fun openReset() = local.update { it.copy(resetDialog = ResetDialog.Choose) }

    fun closeReset() = local.update { it.copy(resetDialog = null) }

    /** A dropped file: imported at once the first time, later imports go through Reset. */
    fun receive(file: File) {
        if (connections.connections.value.isEmpty()) import(file) else local.update { it.copy(resetDialog = ResetDialog.Replace(file)) }
    }

    /** Replaces all Connections with those of [export]; a bad file changes nothing and shows why. */
    fun import(export: File) {
        closeReset()
        viewModelScope.launch {
            val error = connections.import(export)
            val notice = error?.let { Notice(it, isError = true) }
                ?: Notice("Imported ${connections.connections.value.size} Connections from ${export.name}", isError = false)
            local.update { it.copy(notice = notice) }
        }
    }

    /** Reset without a new export. Message Templates are never touched. */
    fun clearMarks() {
        closeReset()
        viewModelScope.launch {
            connections.clearMarkedFlags()
            local.update { it.copy(notice = Notice("All Connections are Pending again", isError = false)) }
        }
    }
}
