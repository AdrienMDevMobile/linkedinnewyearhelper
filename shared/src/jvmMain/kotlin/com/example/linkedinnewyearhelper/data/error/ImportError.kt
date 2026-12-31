package com.example.linkedinnewyearhelper.data.error

sealed interface ImportError {
    data class NotAnExport(val fileName: String, val missing: List<String>) : ImportError

    data class Unreadable(val text: String) : ImportError
}