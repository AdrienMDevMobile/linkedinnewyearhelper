package com.example.linkedinnewyearhelper.data

import com.example.linkedinnewyearhelper.data.models.Connection
import com.example.linkedinnewyearhelper.data.models.Language
import com.example.linkedinnewyearhelper.data.models.MessageTemplate
import com.example.linkedinnewyearhelper.data.models.PLACEHOLDERS

private fun placeholders(c: Connection) = PLACEHOLDERS.zip(listOf(c.firstName, c.lastName, c.company))

/** The Message: [text] with the known placeholders replaced (case-sensitive); any other `{...}` is left as-is. */
fun fillMessage(text: String, c: Connection) = placeholders(c).fold(text) { acc, [token, value] -> acc.replace(token, value) }

/** The `{...}` tokens of [text] that are not known placeholders (typos like `{fristName}`). */
fun unknownPlaceholders(text: String): Set<String> =
    Regex("""\{[^{}]*}""").findAll(text).map { it.value }.filter { it !in PLACEHOLDERS }.toSet()

/** Why [connection]'s Message can't be copied with this Language Version (e.g. "Missing company"), or null if it can. */
fun copyBlockedReason(connection: Connection, template: MessageTemplate, language: Language): String? {
    val text = template.versions[language] ?: return "No $language version"
    val missing = placeholders(connection).filter { (token, value) -> token in text && value.isBlank() }
    return if (missing.isEmpty()) null else "Missing " + missing.joinToString { it.first.removeSurrounding("{", "}").label() }
}

private fun String.label() = replace(Regex("[A-Z]")) { " " + it.value.lowercase() } // lastName -> last name
