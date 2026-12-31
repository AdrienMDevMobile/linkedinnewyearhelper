package com.example.linkedinnewyearhelper.view.uiState

import com.example.linkedinnewyearhelper.data.NameError
import com.example.linkedinnewyearhelper.data.models.Connection
import com.example.linkedinnewyearhelper.data.models.Language
import com.example.linkedinnewyearhelper.data.models.MessageTemplate

data class TemplatesUiState(
    val templates: List<MessageTemplate> = emptyList(),
    /** Unknown placeholders of each Message Template, across its Language Versions, for the list's warning dot. */
    val unknownByTemplate: Map<String, Set<String>> = emptyMap(),
    val selected: MessageTemplate? = null,
    val language: Language = Language.EN,
    val draftName: String = "",
    val nameError: NameError? = null,
    val text: String = "",
    val unknownPlaceholders: Set<String> = emptySet(),
    /** The first Connection and its filled Message, or null without Connections. */
    val preview: Pair<Connection, String>? = null,
    val canAdd: Boolean = true,
    val confirmDelete: Boolean = false,
)
