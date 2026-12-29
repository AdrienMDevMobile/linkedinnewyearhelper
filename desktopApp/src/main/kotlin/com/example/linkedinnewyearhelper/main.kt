package com.example.linkedinnewyearhelper

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "LinkedIn New Year Helper") {
        App()
    }
}
