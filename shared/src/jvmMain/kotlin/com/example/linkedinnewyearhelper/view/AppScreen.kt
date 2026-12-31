package com.example.linkedinnewyearhelper.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.linkedinnewyearhelper.view.view.connections.ConnectionsScreen
import com.example.linkedinnewyearhelper.view.view.connections.SendCounter
import com.example.linkedinnewyearhelper.view.view.shared.AppIcons
import com.example.linkedinnewyearhelper.view.view.shared.Hint
import com.example.linkedinnewyearhelper.view.view.shared.MaterialThemeOnGray
import com.example.linkedinnewyearhelper.view.view.shared.text
import com.example.linkedinnewyearhelper.view.view.templates.TemplatesScreen
import com.example.linkedinnewyearhelper.view.viewmodel.ConnectionsViewModel
import com.example.linkedinnewyearhelper.view.viewmodel.HelperViewModel
import com.example.linkedinnewyearhelper.view.viewmodel.Notice
import com.example.linkedinnewyearhelper.view.viewmodel.ResetDialog
import com.example.linkedinnewyearhelper.view.viewmodel.Tab
import com.example.linkedinnewyearhelper.view.viewmodel.TemplatesViewModel
import linkedinnewyearhelper.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import java.awt.Desktop
import java.awt.Frame
import java.io.File

private val SIDEBAR_FROM = 1200.dp
private const val APP_NAME = "New Year Helper" // a name, not translated

@Composable
fun AppScreen(
    helper: HelperViewModel,
    connectionsViewModel: ConnectionsViewModel,
    templatesViewModel: TemplatesViewModel,
    dataDir: File,
    window: Frame,
) {
    val state by helper.uiState.collectAsState()
    val connectionsState by connectionsViewModel.uiState.collectAsState()
    val openDataFolder = { Desktop.getDesktop().open(dataDir) }

    Surface(Modifier.fillMaxSize().onFileDrop(helper::receive)) {
        BoxWithConstraints {
            val sidebar = maxWidth >= SIDEBAR_FROM
            Row {
                if (sidebar) Sidebar(state.tab, helper::selectTab, openDataFolder) {
                    if (state.tab == Tab.CONNECTIONS && state.connectionCount > 0)
                        SendCounter(connectionsState.sentLastDay, connectionsState.sentLastWeek, Modifier.fillMaxWidth(), floating = false)
                }
                else Rail(state.tab, helper::selectTab, openDataFolder)
                Column(Modifier.weight(1f).fillMaxHeight().padding(start = 24.dp, end = 24.dp, bottom = 16.dp)) {
                    state.notice?.let { NoticeBar(it, helper::dismissNotice) }
                    when (state.tab) {
                        Tab.TEMPLATES -> TemplatesScreen(templatesViewModel)
                        Tab.CONNECTIONS -> if (state.connectionCount == 0) EmptyImport { pickExport(window)?.let(helper::import) }
                        else ConnectionsScreen(connectionsViewModel, onReset = helper::openReset, floatingCounter = !sidebar)
                    }
                }
            }
        }
    }

    when (val dialog = state.resetDialog) {
        ResetDialog.Reset -> AlertDialog(
            onDismissRequest = helper::closeReset,
            title = { Text(stringResource(Res.string.reset_title)) },
            text = { Text(stringResource(Res.string.reset_text, state.messagedCount)) },
            // M3 puts dismiss then confirm buttons in a flow row: they wrap, right-aligned, when FR is too long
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
                Text(stringResource(Res.string.reset_dropped_text, state.connectionCount, dialog.file.name, state.messagedCount))
            },
            confirmButton = { TextButton(onClick = { helper.import(dialog.file) }) { Text(stringResource(Res.string.reset_replace)) } },
            dismissButton = { TextButton(onClick = helper::closeReset) { Text(stringResource(Res.string.cancel)) } },
        )

        null -> {}
    }
}

private val NAV = listOf(
    Triple(Tab.TEMPLATES, Res.string.tab_templates, AppIcons.Edit),
    Triple(Tab.CONNECTIONS, Res.string.tab_connections, AppIcons.People),
)

@Composable
private fun Sidebar(tab: Tab, onSelect: (Tab) -> Unit, onOpenDataFolder: () -> Unit, counter: @Composable () -> Unit) {
    Column(
        Modifier.width(220.dp).fillMaxHeight().background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(horizontal = 12.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(APP_NAME, Modifier.padding(start = 16.dp, top = 4.dp, bottom = 16.dp), style = MaterialTheme.typography.titleMedium)
        NAV.forEach { [t, label, icon] ->
            NavigationDrawerItem(
                label = { Text(stringResource(label)) },
                icon = { Icon(icon, contentDescription = null) },
                selected = tab == t,
                onClick = { onSelect(t) },
            )
        }
        Spacer(Modifier.weight(1f))
        counter()
        TextButton(onClick = onOpenDataFolder) {
            Icon(AppIcons.Folder, contentDescription = null, Modifier.size(18.dp))
            Text(
                stringResource(Res.string.open_data_folder),
                Modifier.padding(start = 8.dp).weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun Rail(tab: Tab, onSelect: (Tab) -> Unit, onOpenDataFolder: () -> Unit) {
    NavigationRail(Modifier.fillMaxHeight(), containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
        NAV.forEach { [t, label, icon] ->
            NavigationRailItem(
                selected = tab == t,
                onClick = { onSelect(t) },
                icon = { Icon(icon, contentDescription = null) },
                label = { Text(stringResource(label)) },
            )
        }
        Spacer(Modifier.weight(1f))
        val folder = stringResource(Res.string.open_data_folder)
        Hint(folder) {
            IconButton(onClick = onOpenDataFolder) { Icon(AppIcons.Folder, contentDescription = folder) }
        }
    }
}

@Composable
private fun NoticeBar(notice: Notice, onDismiss: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        Modifier.padding(top = 12.dp).fillMaxWidth()
            .semantics { liveRegion = if (notice.isError) LiveRegionMode.Assertive else LiveRegionMode.Polite },
        shape = MaterialTheme.shapes.medium,
        color = if (notice.isError) colors.errorContainer else colors.secondaryContainer,
        contentColor = if (notice.isError) colors.onErrorContainer else colors.onSecondaryContainer,
    ) {
        Row(
            Modifier.heightIn(min = 48.dp).padding(start = 16.dp, end = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(if (notice.isError) AppIcons.Error else AppIcons.Info, contentDescription = null)
            Text(notice.text(), Modifier.weight(1f).padding(vertical = 8.dp), style = MaterialTheme.typography.bodyMedium)
            TextButton(onClick = onDismiss, colors = ButtonDefaults.textButtonColors(contentColor = LocalContentColor.current)) {
                Text(stringResource(Res.string.dismiss))
            }
        }
    }
}

@Composable
private fun EmptyImport(onImport: () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val outline = MaterialTheme.colorScheme.outline
        Column(
            Modifier.drawBehind {
                drawRoundRect(
                    outline,
                    cornerRadius = CornerRadius(16.dp.toPx()),
                    style = Stroke(1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 6.dp.toPx()))),
                )
            }.padding(horizontal = 64.dp, vertical = 48.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(AppIcons.Upload, contentDescription = null, Modifier.size(40.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Button(onClick = onImport) { Text(stringResource(Res.string.import_export)) }
            Text(
                stringResource(Res.string.import_drop_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview
@Composable
private fun PreviewSidebar() = MaterialThemeOnGray {
    Box(Modifier.heightIn(max = 600.dp)) {
        Sidebar(Tab.CONNECTIONS, {}, {}) { SendCounter(4, 12, Modifier.fillMaxWidth(), floating = false) }
    }
}

@Preview
@Composable
private fun PreviewRail() = MaterialThemeOnGray { Box(Modifier.heightIn(max = 600.dp)) { Rail(Tab.TEMPLATES, {}, {}) } }

@Preview
@Composable
private fun PreviewNoticeInfo() = MaterialThemeOnGray { NoticeBar(Notice.Imported(212, "Connections.csv")) {} }

@Preview
@Composable
private fun PreviewNoticeError() = MaterialThemeOnGray { NoticeBar(Notice.NotAnExport("c.csv", listOf("First Name", "URL"))) {} }

@Preview
@Composable
private fun PreviewEmptyImport() = MaterialThemeOnGray { Box(Modifier.size(800.dp, 500.dp)) { EmptyImport {} } }
