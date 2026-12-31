package com.example.linkedinnewyearhelper.view.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.linkedinnewyearhelper.data.ConnectionRepository
import com.example.linkedinnewyearhelper.data.ImportError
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

/** What the notice bar says; the view turns it into text. */
sealed interface Notice {
    val isError: Boolean get() = false

    data class Imported(val count: Int, val fileName: String) : Notice
    data object AllPending : Notice
    data class NotAnExport(val fileName: String, val missing: List<String>) : Notice {
        override val isError get() = true
    }

    /** Shown as is: the unreadable connections.csv message, or the system's reason a file could not be read. */
    data class Error(val text: String) : Notice {
        override val isError get() = true
    }
}

sealed interface ResetDialog {
    data object Reset : ResetDialog
    data class DroppedFile(val file: File) : ResetDialog
}

data class HelperUiState(
    val tab: Tab = Tab.CONNECTIONS,
    val notice: Notice? = null,
    val resetDialog: ResetDialog? = null,
    val connectionCount: Int = 0,
    val messagedCount: Int = 0,
)

class HelperViewModel(
    private val connections: ConnectionRepository,
    scope: CoroutineScope = CoroutineScope(Dispatchers.Main.immediate + SupervisorJob()),
) : ViewModel(scope) {
    private val local = MutableStateFlow(HelperUiState(notice = connections.loadError?.let(Notice::Error)))

    val uiState: StateFlow<HelperUiState> = combine(local, connections.connections) { s, list ->
        s.copy(connectionCount = list.size, messagedCount = list.count { it.messagedAt != null })
    }.stateIn(viewModelScope, SharingStarted.Eagerly, local.value)

    fun selectTab(tab: Tab) = local.update { it.copy(tab = tab) }

    fun dismissNotice() = local.update { it.copy(notice = null) }

    fun openReset() = local.update { it.copy(resetDialog = ResetDialog.Reset) }

    fun closeReset() = local.update { it.copy(resetDialog = null) }

    fun receive(file: File) {
        if (connections.connections.value.isEmpty()) import(file) else local.update { it.copy(resetDialog = ResetDialog.DroppedFile(file)) }
    }

    fun import(export: File) {
        closeReset()
        viewModelScope.launch {
            val notice = when (val error = connections.import(export)) {
                null -> Notice.Imported(connections.connections.value.size, export.name)
                is ImportError.NotAnExport -> Notice.NotAnExport(error.fileName, error.missing)
                is ImportError.Unreadable -> Notice.Error(error.text)
            }
            local.update { it.copy(notice = notice) }
        }
    }

    fun clearMarks() {
        closeReset()
        viewModelScope.launch {
            connections.clearMarkedFlags()
            local.update { it.copy(notice = Notice.AllPending) }
        }
    }
}
