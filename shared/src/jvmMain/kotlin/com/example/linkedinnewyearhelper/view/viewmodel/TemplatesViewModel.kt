package com.example.linkedinnewyearhelper.view.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.linkedinnewyearhelper.data.ConnectionRepository
import com.example.linkedinnewyearhelper.data.TemplateRepository
import com.example.linkedinnewyearhelper.data.models.Connection
import com.example.linkedinnewyearhelper.data.models.Language
import com.example.linkedinnewyearhelper.data.models.MAX_TEMPLATES
import com.example.linkedinnewyearhelper.data.models.MessageTemplate
import com.example.linkedinnewyearhelper.data.fillMessage
import com.example.linkedinnewyearhelper.data.nameError
import com.example.linkedinnewyearhelper.data.unknownPlaceholders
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

data class TemplatesUiState(
    val templates: List<MessageTemplate> = emptyList(),
    val selected: MessageTemplate? = null,
    val language: Language = Language.EN,
    /** The name being typed; renamed on [TemplatesViewModel.commitName]. */
    val draftName: String = "",
    val nameError: String? = null,
    /** The saved text of the selected Language Version. */
    val text: String = "",
    val unknownPlaceholders: Set<String> = emptySet(),
    /** The first Connection and its filled Message, or null without Connections. */
    val preview: Pair<Connection, String>? = null,
    val canAdd: Boolean = true,
    val confirmDelete: Boolean = false,
)

class TemplatesViewModel(
    private val templates: TemplateRepository,
    connections: ConnectionRepository,
    scope: CoroutineScope = CoroutineScope(Dispatchers.Main.immediate + SupervisorJob()),
) : ViewModel(scope) {
    private data class Local(
        val selected: String?,
        val language: Language = Language.EN,
        val draftName: String = selected.orEmpty(),
        val confirmDelete: Boolean = false,
    )

    private val local = MutableStateFlow(Local(templates.templates.value.firstOrNull()?.name))

    val uiState: StateFlow<TemplatesUiState> =
        combine(templates.templates, connections.connections, local) { list, people, l ->
            val selected = list.find { it.name == l.selected }
            val text = selected?.versions?.get(l.language).orEmpty()
            TemplatesUiState(
                templates = list,
                selected = selected,
                language = l.language,
                draftName = l.draftName,
                nameError = selected?.let { nameError(l.draftName, list, renaming = it.name) },
                text = text,
                unknownPlaceholders = unknownPlaceholders(text),
                preview = people.firstOrNull()?.let { it to fillMessage(text, it) },
                canAdd = list.size < MAX_TEMPLATES,
                confirmDelete = l.confirmDelete,
            )
        }.stateIn(viewModelScope, SharingStarted.Eagerly, TemplatesUiState())

    fun select(name: String) = local.update { it.copy(selected = name, draftName = name) }

    fun selectLanguage(language: Language) = local.update { it.copy(language = language) }

    /** Adds "New template" (or "New template 2", ...) and selects it. */
    fun add() {
        val list = templates.templates.value
        if (list.size >= MAX_TEMPLATES) return
        val name = generateSequence(1) { it + 1 }.map { if (it == 1) "New template" else "New template $it" }
            .first { nameError(it, list) == null }
        viewModelScope.launch { if (templates.create(name) == null) select(name) }
    }

    fun editName(name: String) = local.update { it.copy(draftName = name) }

    /** Renames to the draft name, if valid. Called on Enter or when leaving the field: each rename moves the folder. */
    fun commitName() {
        val old = local.value.selected ?: return
        val new = local.value.draftName
        if (new == old) return
        viewModelScope.launch { if (templates.rename(old, new) == null) select(new) }
    }

    fun setText(text: String) {
        val name = local.value.selected ?: return
        val language = local.value.language
        viewModelScope.launch { templates.setText(name, language, text) }
    }

    fun askDelete() = local.update { it.copy(confirmDelete = true) }

    fun cancelDelete() = local.update { it.copy(confirmDelete = false) }

    /** Deletes the selected Message Template and its files, then selects the first one left. */
    fun delete() {
        val name = local.value.selected ?: return
        cancelDelete()
        viewModelScope.launch {
            templates.delete(name)
            val next = templates.templates.value.firstOrNull()?.name
            local.update { it.copy(selected = next, draftName = next.orEmpty()) }
        }
    }
}
