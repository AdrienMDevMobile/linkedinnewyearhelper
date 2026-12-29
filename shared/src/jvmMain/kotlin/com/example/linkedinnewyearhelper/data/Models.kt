package com.example.linkedinnewyearhelper.data

import java.time.Instant

/** [id] is the position in the Connections Export (Export order); URLs can be empty, so they can't be the identity. */
data class Connection(
    val id: Int,
    val firstName: String,
    val lastName: String,
    val url: String,
    val company: String,
    val messagedAt: Instant?,
)

enum class Language { EN, FR }

/** [versions] holds only the non-empty Language Versions. */
data class MessageTemplate(val name: String, val versions: Map<Language, String>)

val PLACEHOLDERS = listOf("{firstName}", "{lastName}", "{company}")

const val MAX_TEMPLATES = 10
