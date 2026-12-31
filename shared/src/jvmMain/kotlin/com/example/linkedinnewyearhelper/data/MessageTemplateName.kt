package com.example.linkedinnewyearhelper.data

import com.example.linkedinnewyearhelper.data.models.MAX_TEMPLATES
import com.example.linkedinnewyearhelper.data.models.MessageTemplate

private const val MAX_NAME = 30
private val NAME = Regex("[A-Za-z0-9 _-]+")

/** Why a Message Template name is refused; the view turns it into text. */
sealed interface NameError {
    data object Required : NameError
    data class TooLong(val max: Int) : NameError
    data object InvalidChars : NameError
    data class Duplicate(val name: String) : NameError
    data class TooMany(val max: Int) : NameError
}

fun nameError(name: String, templates: List<MessageTemplate>, renaming: String? = null): NameError? = when {
    name.isEmpty() -> NameError.Required
    name.length > MAX_NAME -> NameError.TooLong(MAX_NAME)
    !NAME.matches(name) -> NameError.InvalidChars
    templates.any { it.name.equals(name, ignoreCase = true) && it.name != renaming } -> NameError.Duplicate(name)
    renaming == null && templates.size >= MAX_TEMPLATES -> NameError.TooMany(MAX_TEMPLATES)
    else -> null
}
