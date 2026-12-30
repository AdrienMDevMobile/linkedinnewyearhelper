package com.example.linkedinnewyearhelper.data

import com.example.linkedinnewyearhelper.data.models.Connection
import org.apache.commons.csv.CSVFormat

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
