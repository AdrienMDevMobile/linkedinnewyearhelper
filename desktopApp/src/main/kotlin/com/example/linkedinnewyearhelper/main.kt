package com.example.linkedinnewyearhelper

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.example.linkedinnewyearhelper.data.ConnectionRepository
import com.example.linkedinnewyearhelper.data.FileConnectionDataSource
import com.example.linkedinnewyearhelper.data.FileTemplateDataSource
import com.example.linkedinnewyearhelper.data.TemplateRepository
import com.example.linkedinnewyearhelper.view.App
import java.io.File

fun main() {
    // outside the .app so a .dmg install can write to it
    val dataDir = File(System.getProperty("user.home"), "Library/Application Support/LinkedInNewYearHelper").apply { mkdirs() }
    val connections = ConnectionRepository(FileConnectionDataSource(dataDir))
    val templates = TemplateRepository(FileTemplateDataSource(dataDir))
    application {
        Window(onCloseRequest = ::exitApplication, title = "LinkedIn New Year Helper") {
            App(connections, templates, dataDir, window)
        }
    }
}
