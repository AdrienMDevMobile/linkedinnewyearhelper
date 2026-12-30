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
import linkedinnewyearhelper.shared.generated.resources.Res
import linkedinnewyearhelper.shared.generated.resources.cancel
import linkedinnewyearhelper.shared.generated.resources.dismiss
import linkedinnewyearhelper.shared.generated.resources.import_drop_hint
import linkedinnewyearhelper.shared.generated.resources.import_export
import linkedinnewyearhelper.shared.generated.resources.open_data_folder
import linkedinnewyearhelper.shared.generated.resources.reset_choose_export
import linkedinnewyearhelper.shared.generated.resources.reset_clear_marks
import linkedinnewyearhelper.shared.generated.resources.reset_dropped_text
import linkedinnewyearhelper.shared.generated.resources.reset_replace
import linkedinnewyearhelper.shared.generated.resources.reset_text
import linkedinnewyearhelper.shared.generated.resources.reset_title
import linkedinnewyearhelper.shared.generated.resources.tab_connections
import linkedinnewyearhelper.shared.generated.resources.tab_templates
import org.jetbrains.compose.resources.stringResource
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
                    Tab(state.tab == Tab.TEMPLATES, onClick = { helper.selectTab(Tab.TEMPLATES) }, text = { Text(stringResource(Res.string.tab_templates)) })
                    Tab(state.tab == Tab.CONNECTIONS, onClick = { helper.selectTab(Tab.CONNECTIONS) }, text = { Text(stringResource(Res.string.tab_connections)) })
                }
                TextButton(onClick = { Desktop.getDesktop().open(dataDir) }) { Text(stringResource(Res.string.open_data_folder)) }
            }
            state.notice?.let { notice ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        notice.text,
                        color = if (notice.isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = helper::dismissNotice) { Text(stringResource(Res.string.dismiss)) }
                }
            }
            when (state.tab) {
                Tab.TEMPLATES -> TemplatesScreen(templatesViewModel)
                Tab.CONNECTIONS -> if (state.connectionCount == 0) {
                    Column(Modifier.fillMaxSize(), Arrangement.Center, Alignment.CenterHorizontally) {
                        Button(onClick = { pickExport(window)?.let(helper::import) }) { Text(stringResource(Res.string.import_export)) }
                        Text(stringResource(Res.string.import_drop_hint), Modifier.padding(top = 8.dp))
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
            title = { Text(stringResource(Res.string.reset_title)) },
            text = { Text(stringResource(Res.string.reset_text, state.messagedCount)) },
            confirmButton = {
                TextButton(onClick = { helper.closeReset(); pickExport(window)?.let(helper::import) }) { Text(stringResource(Res.string.reset_choose_export)) }
                TextButton(onClick = helper::clearMarks) { Text(stringResource(Res.string.reset_clear_marks)) }
            },
            dismissButton = { TextButton(onClick = helper::closeReset) { Text(stringResource(Res.string.cancel)) } },
        )
        is ResetDialog.DroppedFile -> AlertDialog(
            onDismissRequest = helper::closeReset,
            title = { Text(stringResource(Res.string.reset_title)) },
            text = { Text(stringResource(Res.string.reset_dropped_text, state.connectionCount, dialog.file.name, state.messagedCount)) },
            confirmButton = { TextButton(onClick = { helper.import(dialog.file) }) { Text(stringResource(Res.string.reset_replace)) } },
            dismissButton = { TextButton(onClick = helper::closeReset) { Text(stringResource(Res.string.cancel)) } },
        )
        null -> {}
    }
}
