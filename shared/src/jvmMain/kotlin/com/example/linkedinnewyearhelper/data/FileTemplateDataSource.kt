package com.example.linkedinnewyearhelper.data

import com.example.linkedinnewyearhelper.data.models.Language
import com.example.linkedinnewyearhelper.data.models.MessageTemplate
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.file.Files

/** Disk IO of the Message Templates: `templates/<name>/<language>.txt` inside [dataDir]. Writes run on [io]. */
class FileTemplateDataSource(
    dataDir: File,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) {
    private val dir = File(dataDir, "templates")

    fun load(): List<MessageTemplate> =
        (dir.listFiles { f -> f.isDirectory && !f.name.startsWith(".") } ?: emptyArray())
            .map { folder ->
                MessageTemplate(folder.name, Language.entries.mapNotNull { lang ->
                    File(folder, "$lang.txt").takeIf { it.exists() }?.readText()
                        ?.takeIf { it.isNotEmpty() }?.let { lang to it }
                }.toMap())
            }

    suspend fun rename(old: String, new: String) {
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
    }

    suspend fun delete(name: String) {
        withContext(io) { File(dir, name).deleteRecursively() }
    }

    /** Empty [text] removes that Language Version, and the folder once none is left. */
    suspend fun writeText(template: String, language: Language, text: String) {
        withContext(io) {
            val folder = File(dir, template)
            val file = File(folder, "$language.txt")
            if (text.isEmpty()) {
                file.delete()
                if (folder.list()
                        ?.isEmpty() == true
                ) folder.delete() // no Language Version left: not saved
            } else {
                writeAtomically(file, text)
            }
        }
    }
}
