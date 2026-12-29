package com.example.linkedinnewyearhelper.data

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.apache.commons.csv.CSVFormat
import java.io.File
import java.time.Instant

interface ConnectionRepository {
    val connections: StateFlow<List<Connection>>

    /** Why the saved Connections could not be read at startup, or null. */
    val loadError: String?

    /** Emits before every Import and Reset: running countdowns must stop, their ids point at other Connections. */
    val resets: Flow<Unit>

    /** Replaces all Connections with those of [export]. Returns the error and changes nothing on a bad file. */
    suspend fun import(export: File): String?

    /** Sets ([at]) or clears (null) [connection]'s Messaged mark. */
    suspend fun setMessaged(connection: Connection, at: Instant?)

    /** Clears every Messaged mark. */
    suspend fun clearMarks()
}

/** Stores the Connections in `connections.csv` inside [dataDir]. Loads on construction. */
class FileConnectionRepository(
    private val dataDir: File,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) : ConnectionRepository {
    private val file = File(dataDir, "connections.csv")
    private val mutex = Mutex() // one write at a time: they share the temp file

    override var loadError: String? = null
        private set

    private val _connections = MutableStateFlow(load())
    override val connections = _connections.asStateFlow()

    private val _resets = MutableSharedFlow<Unit>()
    override val resets: Flow<Unit> = _resets

    override suspend fun import(export: File): String? {
        val parsed = try {
            withContext(io) { parseExport(export.name, export.readText()) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return e.message ?: "Could not read ${export.name}"
        }
        _resets.emit(Unit)
        save { parsed }
        return null
    }

    override suspend fun setMessaged(connection: Connection, at: Instant?) = save { list ->
        // matched on everything but the mark, so a late countdown can't mark someone from a newer import
        list.map { if (it.copy(messagedAt = null) == connection.copy(messagedAt = null)) it.copy(messagedAt = at) else it }
    }

    override suspend fun clearMarks() {
        _resets.emit(Unit)
        save { list -> list.map { it.copy(messagedAt = null) } }
    }

    private suspend fun save(change: (List<Connection>) -> List<Connection>) = mutex.withLock {
        val list = change(_connections.value)
        _connections.value = list
        val text = StringBuilder()
        CSVFormat.DEFAULT.builder().setHeader(*HEADER).get().print(text).use { printer ->
            list.forEach { printer.printRecord(it.firstName, it.lastName, it.url, it.company, it.messagedAt ?: "") }
        }
        withContext(io) { writeAtomically(file, text.toString()) }
    }

    private fun load(): List<Connection> {
        if (!file.exists()) return emptyList()
        return try {
            CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).get()
                .parse(file.reader()).use { records ->
                    records.mapIndexed { i, r ->
                        Connection(i, r["firstName"], r["lastName"], r["url"], r["company"], r["messagedAt"].ifEmpty { null }?.let(Instant::parse))
                    }
                }
        } catch (e: Exception) {
            // keep the file aside rather than let the next save overwrite it
            val aside = File(dataDir, "connections.csv.unreadable-${System.currentTimeMillis()}")
            file.renameTo(aside)
            loadError = "Could not read connections.csv (${e.message}). It was kept as ${aside.name}; import your Connections Export again."
            emptyList()
        }
    }

    private companion object {
        val HEADER = arrayOf("firstName", "lastName", "url", "company", "messagedAt")
    }
}
