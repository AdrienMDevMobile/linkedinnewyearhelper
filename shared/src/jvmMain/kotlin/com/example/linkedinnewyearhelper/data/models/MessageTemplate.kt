package com.example.linkedinnewyearhelper.data.models

/**
 * Map with language as key : 1 to ensure no two times the same language. 2 : to fetch for a language
 */
data class MessageTemplate(val name: String, val versions: Map<Language, String>)

