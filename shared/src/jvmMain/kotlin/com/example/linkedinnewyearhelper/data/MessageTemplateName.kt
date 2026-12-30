package com.example.linkedinnewyearhelper.data

import com.example.linkedinnewyearhelper.data.models.MAX_TEMPLATES
import com.example.linkedinnewyearhelper.data.models.MessageTemplate

private const val MAX_NAME = 30
private val NAME = Regex("[A-Za-z0-9 _-]+")

typealias NameError = String

/** Why [name] can't be used (as a new name, or as the new name of [renaming]) among [templates], or null if it can. */
fun nameError(name: String, templates: List<MessageTemplate>, renaming: String? = null): NameError? = when {
    name.isEmpty() -> "Name is required"
    name.length > MAX_NAME -> "Name is longer than $MAX_NAME characters"
    !NAME.matches(name) -> "Use only letters, digits, spaces, - and _"
    templates.any { it.name.equals(name, ignoreCase = true) && it.name != renaming } -> "A Message Template named $name already exists"
    renaming == null && templates.size >= MAX_TEMPLATES -> "You can have at most $MAX_TEMPLATES Message Templates"
    else -> null
}
