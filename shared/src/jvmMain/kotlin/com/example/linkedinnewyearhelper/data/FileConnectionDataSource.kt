package com.example.linkedinnewyearhelper.data

import com.example.linkedinnewyearhelper.data.models.Connection
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.apache.commons.csv.CSVFormat
import java.io.File
import java.time.Instant

class FileConnectionDataSource(
    private val dataDir: File,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) {
    private val file = File(dataDir, "connections.csv")

    /** The saved Connections, and the error to show if the file could not be read. Blocking: called once at startup. */
    /** Loading by VM call : That would require a loading screen in the Viewmodels using it.
     * And making sure multiple VMs calling load at the same time are handled well
     * see : research/viewmodel-triggered-load.md **/
    fun load(): Pair<List<Connection>, String?> {
        if (!file.exists()) return emptyList<Connection>() to null
        return try {
            CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).get()
                .parse(file.reader()).use { records ->
                    records.mapIndexed { i, r ->
                        Connection(
                            id = i,
                            firstName = r["firstName"],
                            lastName = r["lastName"],
                            url = r["url"],
                            company = r["company"],
                            position = if (r.isSet("position")) r["position"] else "",
                            messagedAt = r["messagedAt"].ifEmpty { null }?.let(Instant::parse),

                        )
                    }
                } to null
        } catch (e: Exception) {
            setUnreadableFileAside(e)
        }
    }

    private fun setUnreadableFileAside(e: Exception): Pair<List<Connection>, String> {
        val aside = File(dataDir, "connections.csv.unreadable-${System.currentTimeMillis()}")
        file.renameTo(aside)
        return emptyList<Connection>() to "Could not read connections.csv (${e.message}). It was kept as ${aside.name}; import your Connections Export again."
    }

    suspend fun readExport(export: File): String = withContext(io) { export.readText() }

    suspend fun save(list: List<Connection>) = withContext(io) {
        val text = StringBuilder()
        CSVFormat.DEFAULT.builder().setHeader(*HEADER).get().print(text).use { printer ->
            list.forEach {
                printer.printRecord(
                    it.firstName,
                    it.lastName,
                    it.url,
                    it.company,
                    it.messagedAt ?: "",
                    it.position
                )
            }
        }
        writeAtomically(file, text.toString())
    }

    private companion object {
        val HEADER = arrayOf("firstName", "lastName", "url", "company", "messagedAt", "position")
    }
}
