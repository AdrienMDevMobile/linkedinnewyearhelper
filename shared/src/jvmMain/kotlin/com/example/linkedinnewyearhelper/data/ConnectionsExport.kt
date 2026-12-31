package com.example.linkedinnewyearhelper.data

import com.example.linkedinnewyearhelper.data.models.Connection
import org.apache.commons.csv.CSVFormat

private val REQUIRED = listOf("First Name", "Last Name", "URL")
private val HEADER_LINE = Regex("""^﻿?"?First Name"?,""", RegexOption.MULTILINE)

class NotAConnectionsExport(val fileName: String, val missing: List<String>) :
    IllegalArgumentException("$fileName is not a Connections Export: missing ${missing.joinToString()}")

fun parseExport(fileName: String, text: String): List<Connection> {
    // LinkedIn puts note lines before the header row
    val start = HEADER_LINE.find(text)?.range?.first ?: 0
    return CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true)
        .setIgnoreEmptyLines(true).get()
        .parse(text.substring(start).removePrefix("﻿").reader()).use { records ->
            val missing = REQUIRED.filterNot { records.headerMap.containsKey(it) }
            if (missing.isNotEmpty()) throw NotAConnectionsExport(fileName, missing)
            records.map { r ->
                fun field(name: String) = if (r.isSet(name)) r[name].trim() else ""
                Connection(
                    id = 0,
                    firstName = field("First Name"),
                    lastName = field("Last Name"),
                    url = field("URL"),
                    company = field("Company"),
                    messagedAt = null,
                    position = field("Position")
                )
            }
                .filterNot { it.firstName.isEmpty() && it.lastName.isEmpty() }
                .mapIndexed { i, c -> c.copy(id = i) }
        }
}
