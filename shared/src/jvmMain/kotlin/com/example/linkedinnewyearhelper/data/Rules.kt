package com.example.linkedinnewyearhelper.data

import org.apache.commons.csv.CSVFormat
import java.text.Collator
import java.time.Duration
import java.time.Instant

// Business rules: pure functions, no IO, no state.

private fun placeholders(c: Connection) = PLACEHOLDERS.zip(listOf(c.firstName, c.lastName, c.company))

/** The Message: [text] with the known placeholders replaced (case-sensitive); any other `{...}` is left as-is. */
fun fillMessage(text: String, c: Connection) = placeholders(c).fold(text) { acc, (token, value) -> acc.replace(token, value) }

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

/** Pending Connections, alphabetical (first then last name, accent-aware) or in Export order. */
fun pending(connections: List<Connection>, alphabetical: Boolean): List<Connection> {
    val list = connections.filter { it.messagedAt == null }
    if (!alphabetical) return list
    val collator = Collator.getInstance()
    return list.sortedWith(compareBy(collator) { c: Connection -> c.firstName }.thenBy(collator) { it.lastName })
}

/** Messaged Connections, newest mark first. */
fun messaged(connections: List<Connection>): List<Connection> =
    connections.filter { it.messagedAt != null }.sortedByDescending { it.messagedAt }

/** How many Connections were marked Messaged in the last [window]. Reset or unticking lowers it: accepted. */
fun messagedWithin(connections: List<Connection>, window: Duration, now: Instant): Int {
    val since = now - window
    return connections.count { it.messagedAt?.isAfter(since) == true }
}

private const val MAX_NAME = 30
private val NAME = Regex("[A-Za-z0-9 _-]+")

/** Why [name] can't be used (as a new name, or as the new name of [renaming]) among [templates], or null if it can. */
fun nameError(name: String, templates: List<MessageTemplate>, renaming: String? = null): String? = when {
    name.isEmpty() -> "Name is required"
    name.length > MAX_NAME -> "Name is longer than $MAX_NAME characters"
    !NAME.matches(name) -> "Use only letters, digits, spaces, - and _"
    templates.any { it.name.equals(name, ignoreCase = true) && it.name != renaming } -> "A Message Template named $name already exists"
    renaming == null && templates.size >= MAX_TEMPLATES -> "You can have at most $MAX_TEMPLATES Message Templates"
    else -> null
}

private val REQUIRED = listOf("First Name", "Last Name", "URL")
private val HEADER_LINE = Regex("""^﻿?"?First Name"?,""", RegexOption.MULTILINE)

/**
 * The Connections of a Connections Export named [fileName], all Pending, without the nameless ones.
 * Throws with a user-facing message if [text] is not a Connections Export.
 */
fun parseExport(fileName: String, text: String): List<Connection> {
    // LinkedIn puts note lines before the header row
    val start = HEADER_LINE.find(text)?.range?.first ?: 0
    return CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).setIgnoreEmptyLines(true).get()
        .parse(text.substring(start).removePrefix("﻿").reader()).use { records ->
            val missing = REQUIRED.filterNot { records.headerMap.containsKey(it) }
            require(missing.isEmpty()) { "$fileName is not a Connections Export: missing ${missing.joinToString()}" }
            records.map { r ->
                fun field(name: String) = if (r.isSet(name)) r[name].trim() else ""
                Connection(0, field("First Name"), field("Last Name"), field("URL"), field("Company"), null)
            }
                .filterNot { it.firstName.isEmpty() && it.lastName.isEmpty() }
                .mapIndexed { i, c -> c.copy(id = i) }
        }
}
