package com.example.linkedinnewyearhelper.view

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.linkedinnewyearhelper.data.ConnectionRepository
import com.example.linkedinnewyearhelper.data.SystemClipboard
import com.example.linkedinnewyearhelper.data.TemplateRepository
import com.example.linkedinnewyearhelper.view.viewmodel.ConnectionsViewModel
import com.example.linkedinnewyearhelper.view.viewmodel.HelperViewModel
import com.example.linkedinnewyearhelper.view.viewmodel.TemplatesViewModel
import java.awt.Frame
import java.io.File

@Composable
fun App(connections: ConnectionRepository, templates: TemplateRepository, dataDir: File, window: Frame) {
    val helper = viewModel { HelperViewModel(connections) }
    val connectionsViewModel = viewModel {
        ConnectionsViewModel(
            connections,
            templates,
            SystemClipboard
        )
    }
    val templatesViewModel = viewModel { TemplatesViewModel(templates, connections) }

    MaterialTheme {
        AppScreen(helper, connectionsViewModel, templatesViewModel, dataDir, window)
    }
}
