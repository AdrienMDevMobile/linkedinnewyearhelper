package com.example.linkedinnewyearhelper.data

import com.example.linkedinnewyearhelper.data.models.Connection
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File
import java.time.Instant

sealed interface ImportError {
    data class NotAnExport(val fileName: String, val missing: List<String>) : ImportError

    /** The file could not be read: [text] is the system's own message, shown as is. */
    data class Unreadable(val text: String) : ImportError
}

class ConnectionRepository(private val source: FileConnectionDataSource) {
    private val mutex = Mutex() // one write at a time: they share the temp file

    val connections: StateFlow<List<Connection>>
        field = MutableStateFlow(emptyList())
    val loadError: String?

    init {
        val [list, error] = source.load()
        connections.value = list
        loadError = error
    }

    /** Emits before every Import and Reset: running countdowns must stop, their ids point at other Connections. */
    val resets: Flow<Unit>
        field = MutableSharedFlow<Unit>()

    suspend fun import(export: File): ImportError? {
        val parsed = try {
            parseExport(export.name, source.readExport(export))
        } catch (e: CancellationException) {
            throw e
        } catch (e: NotAConnectionsExport) {
            return ImportError.NotAnExport(e.fileName, e.missing)
        } catch (e: Exception) {
            return ImportError.Unreadable(e.message ?: e.toString())
        }
        resets.emit(Unit)
        save { parsed }
        return null
    }

    suspend fun setMessaged(connection: Connection, at: Instant?) = save { list ->
        // matched on everything but the mark, so a late countdown can't mark someone from a newer import
        list.map {
            if (it.copy(messagedAt = null) == connection.copy(messagedAt = null)) it.copy(
                messagedAt = at
            ) else it
        }
    }

    suspend fun clearMarkedFlags() {
        resets.emit(Unit)
        save { list -> list.map { it.copy(messagedAt = null) } }
    }

    private suspend fun save(change: (List<Connection>) -> List<Connection>) = mutex.withLock {
        val list = change(connections.value)
        connections.value = list
        source.save(list)
    }
}
