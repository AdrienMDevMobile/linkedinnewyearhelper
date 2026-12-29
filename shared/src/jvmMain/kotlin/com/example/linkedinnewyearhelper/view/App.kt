@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class, ExperimentalComposeUiApi::class)

package com.example.linkedinnewyearhelper.view

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.TooltipArea
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.draganddrop.dragAndDropTarget
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draganddrop.DragAndDropEvent
import androidx.compose.ui.draganddrop.DragAndDropTarget
import androidx.compose.ui.draganddrop.awtTransferable
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.linkedinnewyearhelper.data.Connection
import com.example.linkedinnewyearhelper.data.ConnectionRepository
import com.example.linkedinnewyearhelper.data.Language
import com.example.linkedinnewyearhelper.data.MAX_TEMPLATES
import com.example.linkedinnewyearhelper.data.MessageTemplate
import com.example.linkedinnewyearhelper.data.PLACEHOLDERS
import com.example.linkedinnewyearhelper.data.SystemClipboard
import com.example.linkedinnewyearhelper.data.TemplateRepository
import java.awt.Desktop
import java.awt.FileDialog
import java.awt.Frame
import java.awt.datatransfer.DataFlavor
import java.io.File
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

@Composable
fun App(connections: ConnectionRepository, templates: TemplateRepository, dataDir: File, window: Frame) {
    val helper = viewModel { HelperViewModel(connections) }
    val connectionsViewModel = viewModel { ConnectionsViewModel(connections, templates, SystemClipboard) }
    val templatesViewModel = viewModel { TemplatesViewModel(templates, connections) }
    val state by helper.uiState.collectAsState()

    fun pickExport(): File? {
        val dialog = FileDialog(window, "Choose Connections.csv", FileDialog.LOAD).apply { isVisible = true }
        return dialog.file?.let { File(dialog.directory, it) }
    }

    val dropTarget = remember {
        object : DragAndDropTarget {
            override fun onDrop(event: DragAndDropEvent): Boolean {
                val file = (event.awtTransferable.getTransferData(DataFlavor.javaFileListFlavor) as? List<*>)?.firstOrNull() as? File
                    ?: return false
                helper.receive(file)
                return true
            }
        }
    }

    MaterialTheme {
        Surface(Modifier.fillMaxSize().dragAndDropTarget(
            shouldStartDragAndDrop = { it.awtTransferable.isDataFlavorSupported(DataFlavor.javaFileListFlavor) },
            target = dropTarget,
        )) {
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
                    Tab.TEMPLATES -> TemplatesTab(templatesViewModel)
                    Tab.CONNECTIONS -> if (state.connectionCount == 0) {
                        Column(Modifier.fillMaxSize(), Arrangement.Center, Alignment.CenterHorizontally) {
                            Button(onClick = { pickExport()?.let(helper::import) }) { Text("Import Connections Export…") }
                            Text("or drop Connections.csv on this window", Modifier.padding(top = 8.dp))
                        }
                    } else {
                        ConnectionsTab(connectionsViewModel, onReset = helper::openReset)
                    }
                }
            }
        }

        when (val dialog = state.resetDialog) {
            ResetDialog.Choose -> AlertDialog(
                onDismissRequest = helper::closeReset,
                title = { Text("Reset the connection list?") },
                text = { Text("Either replace all Connections with a new Connections Export, or keep them and clear the ${state.messagedCount} Messaged marks. Message Templates are kept.") },
                confirmButton = {
                    TextButton(onClick = { helper.closeReset(); pickExport()?.let(helper::import) }) { Text("Choose new export…") }
                    TextButton(onClick = helper::clearMarks) { Text("Clear Messaged marks") }
                },
                dismissButton = { TextButton(onClick = helper::closeReset) { Text("Cancel") } },
            )
            is ResetDialog.Replace -> AlertDialog(
                onDismissRequest = helper::closeReset,
                title = { Text("Reset the connection list?") },
                text = { Text("Replace all ${state.connectionCount} Connections with those of ${dialog.file.name}? The ${state.messagedCount} Messaged marks are cleared. Message Templates are kept.") },
                confirmButton = { TextButton(onClick = { helper.import(dialog.file) }) { Text("Replace") } },
                dismissButton = { TextButton(onClick = helper::closeReset) { Text("Cancel") } },
            )
            null -> {}
        }
    }
}

@Composable
private fun ConnectionsTab(viewModel: ConnectionsViewModel, onReset: () -> Unit) {
    val state by viewModel.uiState.collectAsState()

    Column {
        Row(Modifier.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(if (state.messagedView) "Messaged (${state.messagedCount})" else "Pending (${state.pendingCount})", fontWeight = FontWeight.Bold)
            TextButton(onClick = { viewModel.showMessaged(!state.messagedView) }) {
                Text(if (state.messagedView) "Pending (${state.pendingCount})" else "Messaged (${state.messagedCount})")
            }
            Box(Modifier.weight(1f))
            if (!state.messagedView) SingleChoiceSegmentedButtonRow {
                listOf("Alphabetical" to true, "Export order" to false).forEachIndexed { i, (label, value) ->
                    SegmentedButton(state.alphabetical == value, { viewModel.sortAlphabetically(value) }, SegmentedButtonDefaults.itemShape(i, 2)) { Text(label) }
                }
            }
            OutlinedButton(onClick = onReset, Modifier.padding(start = 8.dp)) { Text("Reset") }
        }
        Box(Modifier.fillMaxSize()) {
            BoxWithConstraints {
                val templates = state.templates
                // copy columns shrink as templates are added; the name column takes the rest
                val columnWidth = if (templates.isEmpty()) 0.dp else min(110.dp, maxWidth * 0.6f / templates.size)
                Column {
                    Row(Modifier.padding(vertical = 4.dp)) {
                        Text("Connection", Modifier.weight(1f), fontWeight = FontWeight.Bold)
                        templates.forEach { t ->
                            Hint(t.name, Modifier.width(columnWidth)) {
                                Text(t.name, maxLines = 3, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    HorizontalDivider()
                    // bottom padding lets the last row scroll above the floating send counter
                    LazyColumn(contentPadding = PaddingValues(bottom = 64.dp)) {
                        items(state.shown, key = { it.id }) { c ->
                            ConnectionRow(viewModel, c, templates, columnWidth, state.messagedView, state.countdowns[c.id])
                        }
                    }
                }
            }
            SendCounter(state.sentLastDay, state.sentLastWeek, Modifier.align(Alignment.BottomEnd).padding(bottom = 12.dp, end = 12.dp))
        }
    }
}

@Composable
private fun SendCounter(day: Int, week: Int, modifier: Modifier) {
    Surface(modifier, shape = MaterialTheme.shapes.medium, tonalElevation = 3.dp, shadowElevation = 3.dp) {
        Hint(if (FRENCH) "Nous vous déconseillons de faire plus de 20 à 30 messages/jour, et 100 à 150 messages/semaine, pour ne pas risquer d'être bloqué."
             else "We advise against sending more than 20–30 messages/day and 100–150 messages/week, to avoid getting blocked.") {
            Text(
                if (FRENCH) "Envoyés : $day en 24 h · $week en 7 jours" else "Sent: $day in 24 h · $week in 7 days",
                Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            )
        }
    }
}

@Composable
private fun ConnectionRow(
    viewModel: ConnectionsViewModel,
    c: Connection,
    templates: List<MessageTemplate>,
    columnWidth: Dp,
    messagedView: Boolean,
    countdownStarted: Instant?,
) {
    val uriHandler = LocalUriHandler.current
    Column(Modifier.padding(vertical = 2.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (messagedView) Checkbox(checked = true, onCheckedChange = { viewModel.setMessaged(c, false) })
            // imports drop nameless rows, but a connections.csv saved before that can still hold some
            val label = listOf("${c.firstName} ${c.lastName}".trim(), c.company).filter { it.isNotBlank() }.joinToString(" · ")
                .ifEmpty { "(no name in the Connections Export)" }
            Column(Modifier.weight(1f)) {
                if (c.url.isBlank()) Text(label)
                else Text(
                    label,
                    color = MaterialTheme.colorScheme.primary,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.clickable { uriHandler.openUri(c.url) },
                )
                c.messagedAt?.let {
                    Text("Messaged " + DATE.format(it.atZone(ZoneId.systemDefault())), style = MaterialTheme.typography.bodySmall)
                }
            }
            templates.forEach { t ->
                Row(Modifier.width(columnWidth)) {
                    Language.entries.forEach { lang ->
                        val blocked = viewModel.blockedReason(c, t, lang)
                        Hint(blocked) {
                            TextButton(
                                onClick = { viewModel.copy(c, t, lang) },
                                enabled = blocked == null,
                                contentPadding = PaddingValues(4.dp),
                                modifier = Modifier.defaultMinSize(minWidth = 1.dp, minHeight = 1.dp),
                            ) { Text(lang.name) }
                        }
                    }
                }
            }
        }
        countdownStarted?.let { started ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                // from the ViewModel's start time, so scrolling the row away and back doesn't restart the bar
                var progress by remember { mutableStateOf(0f) }
                LaunchedEffect(started) {
                    while (true) withFrameMillis { progress = Duration.between(started, Instant.now()).toMillis() / COUNTDOWN_MILLIS.toFloat() }
                }
                LinearProgressIndicator(progress = { progress.coerceIn(0f, 1f) }, modifier = Modifier.weight(1f))
                TextButton(onClick = { viewModel.cancelCountdown(c) }) { Text("Cancel") }
                TextButton(onClick = { viewModel.validateNow(c) }) { Text("Validate now") }
            }
        }
    }
}

@Composable
private fun TemplatesTab(viewModel: TemplatesViewModel) {
    val state by viewModel.uiState.collectAsState()
    val template = state.selected

    Column(Modifier.padding(top = 8.dp)) {
        state.templates.forEach { t ->
            Text(
                t.name,
                Modifier.fillMaxWidth()
                    .background(if (t.name == template?.name) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface)
                    .clickable { viewModel.select(t.name) }
                    .padding(8.dp),
            )
        }
        Hint(if (state.canAdd) null else "You can have at most $MAX_TEMPLATES Message Templates") {
            TextButton(enabled = state.canAdd, onClick = viewModel::add) { Text("+ Add") }
        }
        if (template == null) return@Column
        HorizontalDivider()

        // text fields keep their own buffer: they must be updated synchronously, and the uiState arrives a frame later
        var name by remember(template.name) { mutableStateOf(template.name) }
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it; viewModel.editName(it) },
                label = { Text("Name") },
                isError = state.nameError != null,
                supportingText = { state.nameError?.let { Text(it) } },
                singleLine = true,
                keyboardActions = KeyboardActions(onDone = { viewModel.commitName() }),
                modifier = Modifier.weight(1f).onFocusChanged { if (!it.isFocused) viewModel.commitName() },
            )
            TextButton(onClick = viewModel::askDelete) { Text("Delete") }
        }

        PrimaryTabRow(selectedTabIndex = state.language.ordinal) {
            Language.entries.forEach { lang -> Tab(state.language == lang, onClick = { viewModel.selectLanguage(lang) }, text = { Text(lang.name) }) }
        }
        val saved = template.versions[state.language].orEmpty()
        var value by remember(template.name, state.language) { mutableStateOf(TextFieldValue(saved, TextRange(saved.length))) }
        var everFocused by remember(template.name, state.language) { mutableStateOf(false) }
        fun edit(new: TextFieldValue) {
            if (new.text != value.text) viewModel.setText(new.text) // not on cursor-only moves
            value = new
        }
        Row(Modifier.padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            PLACEHOLDERS.forEach { token ->
                OutlinedButton(onClick = {
                    // at the cursor, replacing the selection; at the end if the text area was never focused
                    val range = if (everFocused) value.selection else TextRange(value.text.length)
                    val text = value.text.replaceRange(range.min, range.max, token)
                    edit(TextFieldValue(text, TextRange(range.min + token.length)))
                }) { Text(token) }
            }
        }
        OutlinedTextField(
            value = value,
            onValueChange = ::edit,
            label = { Text("${state.language.name} version") },
            modifier = Modifier.fillMaxWidth().height(180.dp).onFocusChanged { if (it.isFocused) everFocused = true },
        )
        if (state.unknownPlaceholders.isNotEmpty()) Text("Unknown placeholder: ${state.unknownPlaceholders.joinToString()}", color = MaterialTheme.colorScheme.error)
        if (template.versions.isEmpty()) Text("Write an EN or FR version to save this Message Template.", color = MaterialTheme.colorScheme.error)
        state.preview?.let { (c, message) ->
            Text("Preview for ${c.firstName} ${c.lastName}", Modifier.padding(top = 8.dp), fontWeight = FontWeight.Bold)
            Text(message)
        }
    }

    if (state.confirmDelete) AlertDialog(
        onDismissRequest = viewModel::cancelDelete,
        title = { Text("Delete ${template?.name}?") },
        text = { Text("Its EN and FR versions are deleted from the data folder.") },
        confirmButton = { TextButton(onClick = viewModel::delete) { Text("Delete") } },
        dismissButton = { TextButton(onClick = viewModel::cancelDelete) { Text("Cancel") } },
    )
}

/** Shows [text] on hover, or just [content] when [text] is null. */
@Composable
private fun Hint(text: String?, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    if (text == null) return Box(modifier) { content() }
    TooltipArea(
        tooltip = { Surface(color = MaterialTheme.colorScheme.inverseSurface, shape = MaterialTheme.shapes.small) { Text(text, Modifier.padding(6.dp), color = MaterialTheme.colorScheme.inverseOnSurface) } },
        modifier = modifier,
    ) { content() }
}

private val DATE = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM)

private val FRENCH = Locale.getDefault().language == "fr"
