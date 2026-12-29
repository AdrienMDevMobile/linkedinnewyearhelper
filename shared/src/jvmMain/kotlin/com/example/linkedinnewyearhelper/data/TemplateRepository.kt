package com.example.linkedinnewyearhelper.data

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.file.Files

interface TemplateRepository {
    /** Sorted by name, case-insensitive. */
    val templates: StateFlow<List<MessageTemplate>>

    /** Returns the [nameError], or null on success. Nothing is written to disk until a Language Version has text. */
    suspend fun create(name: String): String?

    /** Returns the [nameError], or null on success. */
    suspend fun rename(old: String, new: String): String?

    suspend fun delete(name: String)

    /** Empty [text] removes that Language Version. */
    suspend fun setText(template: String, language: Language, text: String)
}

/** Stores each Message Template as `templates/<name>/<language>.txt` inside [dataDir]. Loads on construction. */
class FileTemplateRepository(
    dataDir: File,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) : TemplateRepository {
    private val dir = File(dataDir, "templates")
    private val mutex = Mutex()

    private val _templates = MutableStateFlow(load())
    override val templates = _templates.asStateFlow()

    override suspend fun create(name: String): String? = mutex.withLock {
        nameError(name, _templates.value)?.let { return it }
        put(_templates.value + MessageTemplate(name, emptyMap()))
        null
    }

    override suspend fun rename(old: String, new: String): String? = mutex.withLock {
        nameError(new, _templates.value, renaming = old)?.let { return it }
        withContext(io) {
            val from = File(dir, old)
            val to = File(dir, new)
            if (from.exists() && old.equals(new, ignoreCase = true)) {
                // via a temp name: a case-only rename is a no-op for Files.move on the case-insensitive macOS filesystem
                val tmp = File(dir, ".rename-$new")
                Files.move(from.toPath(), tmp.toPath())
                Files.move(tmp.toPath(), to.toPath())
            } else if (from.exists()) {
                Files.move(from.toPath(), to.toPath())
            }
        }
        put(_templates.value.map { if (it.name == old) it.copy(name = new) else it })
        null
    }

    override suspend fun delete(name: String) = mutex.withLock {
        put(_templates.value.filterNot { it.name == name })
        withContext(io) { File(dir, name).deleteRecursively() }
        Unit
    }

    override suspend fun setText(template: String, language: Language, text: String) = mutex.withLock {
        // state first, so the editor's preview doesn't wait for the disk
        put(_templates.value.map {
            if (it.name != template) it
            else it.copy(versions = if (text.isEmpty()) it.versions - language else it.versions + (language to text))
        })
        withContext(io) {
            val folder = File(dir, template)
            val file = File(folder, "$language.txt")
            if (text.isEmpty()) {
                file.delete()
                if (folder.list()?.isEmpty() == true) folder.delete() // no Language Version left: not saved
            } else {
                writeAtomically(file, text)
            }
        }
    }

    private fun put(list: List<MessageTemplate>) {
        _templates.value = list.sortedBy { it.name.lowercase() }
    }

    private fun load(): List<MessageTemplate> =
        (dir.listFiles { f -> f.isDirectory && !f.name.startsWith(".") } ?: emptyArray())
            .map { folder ->
                MessageTemplate(folder.name, Language.entries.mapNotNull { lang ->
                    File(folder, "$lang.txt").takeIf { it.exists() }?.readText()?.takeIf { it.isNotEmpty() }?.let { lang to it }
                }.toMap())
            }
            .sortedBy { it.name.lowercase() }
}
