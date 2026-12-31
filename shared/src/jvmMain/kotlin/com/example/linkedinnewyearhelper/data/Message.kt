package com.example.linkedinnewyearhelper.data

import com.example.linkedinnewyearhelper.data.models.Connection
import com.example.linkedinnewyearhelper.data.models.Language
import com.example.linkedinnewyearhelper.data.models.MessageTemplate
import com.example.linkedinnewyearhelper.data.models.PLACEHOLDERS

private fun placeholders(c: Connection) = PLACEHOLDERS.zip(listOf(c.firstName, c.lastName, c.company))

fun fillMessage(text: String, c: Connection) = placeholders(c).fold(text) { acc, [token, value] -> acc.replace(token, value) }

fun unknownPlaceholders(text: String): Set<String> =
    Regex("""\{[^{}]*}""").findAll(text).map { it.value }.filter { it !in PLACEHOLDERS }.toSet()

/** Why a Message can't be copied; the view turns it into text. */
sealed interface CopyBlocked {
    data class NoVersion(val language: Language) : CopyBlocked

    /** Placeholders used by the Language Version whose field is blank, e.g. `{company}`, in [PLACEHOLDERS] order. */
    data class Missing(val placeholders: List<String>) : CopyBlocked
}

fun copyBlockedReason(connection: Connection, template: MessageTemplate, language: Language): CopyBlocked? {
    val text = template.versions[language] ?: return CopyBlocked.NoVersion(language)
    val missing = placeholders(connection).filter { [token, value] -> token in text && value.isBlank() }
    return if (missing.isEmpty()) null else CopyBlocked.Missing(missing.map { it.first })
}
