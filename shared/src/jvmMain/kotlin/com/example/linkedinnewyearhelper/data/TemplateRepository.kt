package com.example.linkedinnewyearhelper.data

import com.example.linkedinnewyearhelper.data.models.Language
import com.example.linkedinnewyearhelper.data.models.MessageTemplate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class TemplateRepository(private val source: FileTemplateDataSource) {
    private val mutex = Mutex()

    val templates: StateFlow<List<MessageTemplate>>
        field = MutableStateFlow(source.load().sortedBy { it.name.lowercase() })

    suspend fun create(name: String): NameError? = mutex.withLock {
        nameError(name, templates.value)?.let { return it }
        put(templates.value + MessageTemplate(name, emptyMap()))
        null
    }

    suspend fun rename(old: String, new: String): NameError? = mutex.withLock {
        nameError(new, templates.value, renaming = old)?.let { return it }
        source.rename(old, new)
        put(templates.value.map { if (it.name == old) it.copy(name = new) else it })
        null
    }

    suspend fun delete(name: String) = mutex.withLock {
        put(templates.value.filterNot { it.name == name })
        source.delete(name)
    }

    /** Empty [text] removes that Language Version. */
    suspend fun setText(template: String, language: Language, text: String) = mutex.withLock {
        // state first, so the editor's preview doesn't wait for the disk
        put(templates.value.map {
            if (it.name != template) it
            else it.copy(versions = if (text.isEmpty()) it.versions - language else it.versions + (language to text))
        })
        source.writeText(template, language, text)
    }

    private fun put(list: List<MessageTemplate>) {
        templates.value = list.sortedBy { it.name.lowercase() }
    }
}
