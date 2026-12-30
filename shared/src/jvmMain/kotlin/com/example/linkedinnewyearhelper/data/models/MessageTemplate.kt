package com.example.linkedinnewyearhelper.data.models

/** [versions] holds only the non-empty Language Versions. */
data class MessageTemplate(val name: String, val versions: Map<Language, String>)