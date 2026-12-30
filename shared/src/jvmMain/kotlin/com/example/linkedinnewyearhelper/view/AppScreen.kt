@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.linkedinnewyearhelper.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.linkedinnewyearhelper.view.view.connections.ConnectionsScreen
import com.example.linkedinnewyearhelper.view.view.templates.TemplatesScreen
import com.example.linkedinnewyearhelper.view.viewmodel.ConnectionsViewModel
import com.example.linkedinnewyearhelper.view.viewmodel.HelperViewModel
import com.example.linkedinnewyearhelper.view.viewmodel.ResetDialog
import com.example.linkedinnewyearhelper.view.viewmodel.Tab
import com.example.linkedinnewyearhelper.view.viewmodel.TemplatesViewModel
import java.awt.Desktop
import java.awt.Frame
import java.io.File

@Composable
fun AppScreen(
    helper: HelperViewModel,
    connectionsViewModel: ConnectionsViewModel,
    templatesViewModel: TemplatesViewModel,
    dataDir: File,
    window: Frame,
) {
    val state by helper.uiState.collectAsState()

    Surface(Modifier.fillMaxSize().onFileDrop(helper::receive)) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PrimaryTabRow(selectedTabIndex = state.tab.ordinal, modifier = Modifier.weight(1f)) {
                    Tab(state.tab == Tab.TEMPLATES, onClick = { helper.selectTab(Tab.TEMPLATES) }, text = { Text("Message Template") })
                    Tab(state.tab == Tab.CONNECTIONS, onClick = { helper.selectTab(Tab.CONNECTIONS) }, text = { Text("Connections") })
                }
                TextButton(onClick = { Desktop.getDesktop().open(dataDir) }) { Text("Open data folder") }
            }
            state.notice?.let { notice ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        notice.text,
                        color = if (notice.isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = helper::dismissNotice) { Text("Dismiss") }
                }
            }
            when (state.tab) {
                Tab.TEMPLATES -> TemplatesScreen(templatesViewModel)
                Tab.CONNECTIONS -> if (state.connectionCount == 0) {
                    Column(Modifier.fillMaxSize(), Arrangement.Center, Alignment.CenterHorizontally) {
                        Button(onClick = { pickExport(window)?.let(helper::import) }) { Text("Import Connections Export…") }
                        Text("or drop Connections.csv on this window", Modifier.padding(top = 8.dp))
                    }
                } else {
                    ConnectionsScreen(connectionsViewModel, onReset = helper::openReset)
                }
            }
        }
    }

    when (val dialog = state.resetDialog) {
        ResetDialog.Reset -> AlertDialog(
            onDismissRequest = helper::closeReset,
            title = { Text("Reset the connection list?") },
            text = { Text("Either replace all Connections with a new Connections Export, or keep them and clear the ${state.messagedCount} Messaged marks. Message Templates are kept.") },
            confirmButton = {
                TextButton(onClick = { helper.closeReset(); pickExport(window)?.let(helper::import) }) { Text("Choose new export…") }
                TextButton(onClick = helper::clearMarks) { Text("Clear Messaged marks") }
            },
            dismissButton = { TextButton(onClick = helper::closeReset) { Text("Cancel") } },
        )
        is ResetDialog.DroppedFile -> AlertDialog(
            onDismissRequest = helper::closeReset,
            title = { Text("Reset the connection list?") },
            text = { Text("Replace all ${state.connectionCount} Connections with those of ${dialog.file.name}? The ${state.messagedCount} Messaged marks are cleared. Message Templates are kept.") },
            confirmButton = { TextButton(onClick = { helper.import(dialog.file) }) { Text("Replace") } },
            dismissButton = { TextButton(onClick = helper::closeReset) { Text("Cancel") } },
        )
        null -> {}
    }
}
