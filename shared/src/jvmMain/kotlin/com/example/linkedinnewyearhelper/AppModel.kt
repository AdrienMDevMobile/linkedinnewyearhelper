package com.example.linkedinnewyearhelper

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.apache.commons.csv.CSVFormat
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.text.Collator
import java.time.Duration
import java.time.Instant

/** How long after a copy a Pending Connection is marked Messaged, unless cancelled. */
const val COUNTDOWN_MILLIS = 3_000L

val PLACEHOLDERS = listOf("{firstName}", "{lastName}", "{company}")

private fun placeholders(c: Connection) = PLACEHOLDERS.zip(listOf(c.firstName, c.lastName, c.company))

/** The Message: [text] with the known placeholders replaced (case-sensitive); any other `{...}` is left as-is. */
fun fillMessage(text: String, c: Connection) = placeholders(c).fold(text) { acc, (token, value) -> acc.replace(token, value) }

interface Clipboard {
    fun put(text: String)
}

/** [id] is the position in the Connections Export (Export order); URLs can be empty, so they can't be the identity. */
data class Connection(
    val id: Int,
    val firstName: String,
    val lastName: String,
    val url: String,
    val company: String,
    val messagedAt: Instant?,
)

enum class Language { EN, FR }

/** [versions] holds only the non-empty Language Versions. */
data class MessageTemplate(val name: String, val versions: Map<Language, String>)

/** The app state: the only thing the UI talks to. Loads the data folder on construction, saves on every change. */
class AppModel(
    private val dataDir: File,
    private val clipboard: Clipboard,
    private val scope: CoroutineScope,
    private val clock: () -> Instant = Instant::now,
) {
    private val jobs = mutableMapOf<Int, Job>()

    private val connectionsFile = File(dataDir, "connections.csv")
    private val templatesDir = File(dataDir, "templates")

    /** Last user-facing error (bad file, invalid name, missing field...), or null. Declared first: loading can set it. */
    var error: String? by mutableStateOf(null)

    var connections: List<Connection> by mutableStateOf(loadConnections())
        private set

    /** Sorted by name, case-insensitive. */
    var templates: List<MessageTemplate> by mutableStateOf(loadTemplates())
        private set

    /** Running Messaged countdowns: Connection id to when it started. */
    var countdowns: Map<Int, Instant> by mutableStateOf(emptyMap())
        private set

    /** Why [connection]'s Message can't be copied with this Language Version (e.g. "Missing company"), or null if it can. */
    fun copyBlockedReason(connection: Connection, template: String, language: Language): String? {
        val text = templates.find { it.name == template }?.versions?.get(language) ?: return "No $language version"
        val missing = placeholders(connection).filter { (token, value) -> token in text && value.isBlank() }
        return if (missing.isEmpty()) null else "Missing " + missing.joinToString { it.first.removeSurrounding("{", "}").label() }
    }

    /** Puts [connection]'s Message on the clipboard. If it can't be filled, sets [error] and copies nothing. */
    fun copy(connection: Connection, template: String, language: Language) {
        copyBlockedReason(connection, template, language)?.let { error = it; return }
        val text = templates.first { it.name == template }.versions.getValue(language)
        clipboard.put(fillMessage(text, connection))
        error = null
        val id = connection.id
        if (current(id).messagedAt == null && id !in jobs) {
            // the mark is only saved when the countdown ends, so quitting mid-countdown marks nothing
            jobs[id] = scope.launch {
                delay(COUNTDOWN_MILLIS)
                jobs.remove(id)
                setMessaged(current(id), true)
            }
            countdowns = countdowns + (id to clock())
        }
    }

    fun cancelCountdown(connection: Connection) {
        jobs.remove(connection.id)?.cancel()
        countdowns = countdowns - connection.id
    }

    fun validateNow(connection: Connection) = setMessaged(connection, true)

    /** Sets or clears the Messaged mark by hand; also ends any running countdown for it. */
    fun setMessaged(connection: Connection, messaged: Boolean) {
        cancelCountdown(connection)
        saveConnections(connections.map {
            if (it.id == connection.id) it.copy(messagedAt = if (messaged) clock() else null) else it
        })
    }

    private fun current(id: Int) = connections.first { it.id == id }

    private fun String.label() = replace(Regex("[A-Z]")) { " " + it.value.lowercase() } // lastName -> last name

    /** Replaces all Connections with those of [export]. On a bad file, sets [error] and changes nothing. */
    fun importConnections(export: File): Boolean {
        val parsed = try {
            parseExport(export)
        } catch (e: Exception) {
            error = e.message ?: "Could not read ${export.name}"
            return false
        }
        error = null
        cancelAllCountdowns() // ids would point at the new Connections
        saveConnections(parsed)
        return true
    }

    /**
     * Reset: with [newExport], replaces all Connections (only if it parses; otherwise sets [error] and changes nothing).
     * Without it, clears every Messaged mark. Message Templates are never touched.
     */
    fun reset(newExport: File? = null): Boolean {
        if (newExport != null) return importConnections(newExport)
        cancelAllCountdowns()
        saveConnections(connections.map { it.copy(messagedAt = null) })
        return true
    }

    /** Pending Connections, alphabetical (first then last name, accent-aware) or in Export order. */
    fun pending(alphabetical: Boolean): List<Connection> {
        val list = connections.filter { it.messagedAt == null }
        if (!alphabetical) return list
        val collator = Collator.getInstance()
        return list.sortedWith(compareBy(collator) { c: Connection -> c.firstName }.thenBy(collator) { it.lastName })
    }

    /** Messaged Connections, newest mark first. */
    fun messaged(): List<Connection> = connections.filter { it.messagedAt != null }.sortedByDescending { it.messagedAt }

    /** How many Connections were marked Messaged in the last [window]. Reset or unticking lowers it: accepted. */
    fun messagedWithin(window: Duration): Int {
        val since = clock() - window
        return connections.count { it.messagedAt?.isAfter(since) == true }
    }

    /** Why [name] can't be used (as a new name, or as the new name of [renaming]), or null if it can. */
    fun nameError(name: String, renaming: String? = null): String? = when {
        name.isEmpty() -> "Name is required"
        name.length > MAX_NAME -> "Name is longer than $MAX_NAME characters"
        !NAME.matches(name) -> "Use only letters, digits, spaces, - and _"
        templates.any { it.name.equals(name, ignoreCase = true) && it.name != renaming } -> "A Message Template named $name already exists"
        renaming == null && templates.size >= MAX_TEMPLATES -> "You can have at most $MAX_TEMPLATES Message Templates"
        else -> null
    }

    /** Returns the error, or null on success. Nothing is written to disk until a Language Version has text. */
    fun createTemplate(name: String): String? {
        nameError(name)?.let { return it }
        putTemplates(templates + MessageTemplate(name, emptyMap()))
        return null
    }

    /** Returns the error, or null on success. */
    fun renameTemplate(old: String, new: String): String? {
        nameError(new, renaming = old)?.let { return it }
        val from = File(templatesDir, old)
        val to = File(templatesDir, new)
        if (from.exists() && old.equals(new, ignoreCase = true)) {
            // via a temp name: a case-only rename is a no-op for Files.move on the case-insensitive macOS filesystem
            val tmp = File(templatesDir, ".rename-$new")
            Files.move(from.toPath(), tmp.toPath())
            Files.move(tmp.toPath(), to.toPath())
        } else if (from.exists()) {
            Files.move(from.toPath(), to.toPath())
        }
        putTemplates(templates.map { if (it.name == old) it.copy(name = new) else it })
        return null
    }

    fun deleteTemplate(name: String) {
        File(templatesDir, name).deleteRecursively()
        putTemplates(templates.filterNot { it.name == name })
    }

    fun setText(template: String, language: Language, text: String) {
        val dir = File(templatesDir, template)
        val file = File(dir, "$language.txt")
        if (text.isEmpty()) {
            file.delete()
            if (dir.list()?.isEmpty() == true) dir.delete() // no Language Version left: not saved
        } else {
            writeAtomically(file, text)
        }
        putTemplates(templates.map {
            if (it.name != template) it
            else it.copy(versions = if (text.isEmpty()) it.versions - language else it.versions + (language to text))
        })
    }

    private fun putTemplates(list: List<MessageTemplate>) {
        templates = list.sortedBy { it.name.lowercase() }
    }

    private fun loadTemplates(): List<MessageTemplate> =
        (templatesDir.listFiles { f -> f.isDirectory && !f.name.startsWith(".") } ?: emptyArray())
            .map { dir ->
                MessageTemplate(dir.name, Language.entries.mapNotNull { lang ->
                    File(dir, "$lang.txt").takeIf { it.exists() }?.readText()?.takeIf { it.isNotEmpty() }?.let { lang to it }
                }.toMap())
            }
            .sortedBy { it.name.lowercase() }

    private fun cancelAllCountdowns() {
        jobs.values.forEach { it.cancel() }
        jobs.clear()
        countdowns = emptyMap()
    }

    private fun saveConnections(list: List<Connection>) {
        connections = list
        val text = StringBuilder()
        CSVFormat.DEFAULT.builder().setHeader(*STORE_HEADER).get().print(text).use { printer ->
            list.forEach { printer.printRecord(it.firstName, it.lastName, it.url, it.company, it.messagedAt ?: "") }
        }
        writeAtomically(connectionsFile, text.toString())
    }

    private fun loadConnections(): List<Connection> {
        if (!connectionsFile.exists()) return emptyList()
        return try {
            CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).get()
                .parse(connectionsFile.reader()).use { records ->
                    records.mapIndexed { i, r ->
                        Connection(i, r["firstName"], r["lastName"], r["url"], r["company"], r["messagedAt"].ifEmpty { null }?.let(Instant::parse))
                    }
                }
        } catch (e: Exception) {
            // keep the file aside rather than let the next save overwrite it
            val aside = File(dataDir, "connections.csv.unreadable-${System.currentTimeMillis()}")
            connectionsFile.renameTo(aside)
            error = "Could not read connections.csv (${e.message}). It was kept as ${aside.name}; import your Connections Export again."
            emptyList()
        }
    }

    private fun writeAtomically(file: File, text: String) {
        file.parentFile.mkdirs()
        val tmp = File(file.parentFile, file.name + ".tmp")
        tmp.writeText(text)
        Files.move(tmp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
    }

    private companion object {
        const val MAX_TEMPLATES = 10
        const val MAX_NAME = 30
        val NAME = Regex("[A-Za-z0-9 _-]+")
        val STORE_HEADER = arrayOf("firstName", "lastName", "url", "company", "messagedAt")
        val REQUIRED = listOf("First Name", "Last Name", "URL")
        val HEADER_LINE = Regex("""^﻿?"?First Name"?,""", RegexOption.MULTILINE)

        fun parseExport(export: File): List<Connection> {
            val text = export.readText()
            // LinkedIn puts note lines before the header row
            val start = HEADER_LINE.find(text)?.range?.first ?: 0
            return CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).setIgnoreEmptyLines(true).get()
                .parse(text.substring(start).removePrefix("﻿").reader()).use { records ->
                    val missing = REQUIRED.filterNot { records.headerMap.containsKey(it) }
                    require(missing.isEmpty()) { "${export.name} is not a Connections Export: missing ${missing.joinToString()}" }
                    records.map { r ->
                        fun field(name: String) = if (r.isSet(name)) r[name].trim() else ""
                        Connection(0, field("First Name"), field("Last Name"), field("URL"), field("Company"), null)
                    }
                        .filterNot { it.firstName.isEmpty() && it.lastName.isEmpty() }
                        .mapIndexed { i, c -> c.copy(id = i) }
                }
        }
    }
}
