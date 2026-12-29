package com.example.linkedinnewyearhelper

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.example.linkedinnewyearhelper.data.FileConnectionRepository
import com.example.linkedinnewyearhelper.data.FileTemplateRepository
import com.example.linkedinnewyearhelper.view.App
import java.io.File

fun main() {
    // outside the .app so a .dmg install can write to it
    val dataDir = File(System.getProperty("user.home"), "Library/Application Support/LinkedInNewYearHelper").apply { mkdirs() }
    val connections = FileConnectionRepository(dataDir)
    val templates = FileTemplateRepository(dataDir)
    application {
        Window(onCloseRequest = ::exitApplication, title = "LinkedIn New Year Helper") {
            App(connections, templates, dataDir, window)
        }
    }
}
