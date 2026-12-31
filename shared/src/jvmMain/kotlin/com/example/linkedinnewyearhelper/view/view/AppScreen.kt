package com.example.linkedinnewyearhelper.view.view

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.linkedinnewyearhelper.view.onFileDrop
import com.example.linkedinnewyearhelper.view.pickExport
import com.example.linkedinnewyearhelper.view.view.connections.ConnectionsScreen
import com.example.linkedinnewyearhelper.view.view.global.EmptyImport
import com.example.linkedinnewyearhelper.view.view.global.NoticeBar
import com.example.linkedinnewyearhelper.view.view.global.SIDEBAR_COLLAPSED
import com.example.linkedinnewyearhelper.view.view.global.Sidebar
import com.example.linkedinnewyearhelper.view.view.templates.TemplatesScreen
import com.example.linkedinnewyearhelper.view.viewmodel.ConnectionsViewModel
import com.example.linkedinnewyearhelper.view.viewmodel.HelperViewModel
import com.example.linkedinnewyearhelper.view.viewmodel.ResetDialog
import com.example.linkedinnewyearhelper.view.viewmodel.Tab
import com.example.linkedinnewyearhelper.view.viewmodel.TemplatesViewModel
import linkedinnewyearhelper.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import java.awt.Desktop
import java.awt.Frame
import java.io.File

const val APP_NAME = "New Year Helper" // a name, not translated

@Composable
fun AppScreen(
    helper: HelperViewModel,
    connectionsViewModel: ConnectionsViewModel,
    templatesViewModel: TemplatesViewModel,
    dataDir: File,
    window: Frame,
) {
    val state by helper.uiState.collectAsState()
    val openDataFolder = { Desktop.getDesktop().open(dataDir) }

    Surface(Modifier.fillMaxSize().onFileDrop(helper::receive)) {
        Box {
            Column(
                Modifier.fillMaxSize()
                    .padding(start = SIDEBAR_COLLAPSED + 24.dp, end = 24.dp, bottom = 16.dp)
            ) {
                state.notice?.let { NoticeBar(it, helper::dismissNotice) }
                when (state.tab) {
                    Tab.TEMPLATES -> TemplatesScreen(templatesViewModel)
                    Tab.CONNECTIONS -> if (state.connectionCount == 0) EmptyImport {
                        pickExport(
                            window
                        )?.let(helper::import)
                    }
                    else ConnectionsScreen(
                        connectionsViewModel,
                        onReset = helper::openReset,
                        floatingCounter = true
                    )
                }
            }
            // drawn after the content so the expanded sidebar overlays it
            Sidebar(state.tab, helper::selectTab, openDataFolder)
        }
    }

    when (val dialog = state.resetDialog) {
        ResetDialog.Reset -> AlertDialog(
            onDismissRequest = helper::closeReset,
            title = { Text(stringResource(Res.string.reset_title)) },
            text = { Text(stringResource(Res.string.reset_text, state.messagedCount)) },
            confirmButton = {
                TextButton(onClick = helper::clearMarks) { Text(stringResource(Res.string.reset_clear_marks)) }
                TextButton(onClick = { helper.closeReset(); pickExport(window)?.let(helper::import) }) {
                    Text(stringResource(Res.string.reset_choose_export))
                }
            },
            dismissButton = { TextButton(onClick = helper::closeReset) { Text(stringResource(Res.string.cancel)) } },
        )

        is ResetDialog.DroppedFile -> AlertDialog(
            onDismissRequest = helper::closeReset,
            title = { Text(stringResource(Res.string.reset_title)) },
            text = {
                Text(
                    stringResource(
                        Res.string.reset_dropped_text,
                        state.connectionCount,
                        dialog.file.name,
                        state.messagedCount
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = { helper.import(dialog.file) }) {
                    Text(
                        stringResource(Res.string.reset_replace)
                    )
                }
            },
            dismissButton = { TextButton(onClick = helper::closeReset) { Text(stringResource(Res.string.cancel)) } },
        )

        null -> {}
    }
}
