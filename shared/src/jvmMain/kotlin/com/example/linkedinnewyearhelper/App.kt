@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class, ExperimentalComposeUiApi::class)

package com.example.linkedinnewyearhelper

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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import java.awt.Desktop
import java.awt.FileDialog
import java.awt.Frame
import java.awt.Toolkit
import java.awt.datatransfer.DataFlavor
import java.awt.datatransfer.StringSelection
import java.io.File
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import kotlinx.coroutines.delay

object SystemClipboard : Clipboard {
    override fun put(text: String) = Toolkit.getDefaultToolkit().systemClipboard.setContents(StringSelection(text), null)
}

@Composable
fun App(dataDir: File, window: Frame) {
    val scope = rememberCoroutineScope()
    // shortcut: file IO runs on the UI thread; fine for a few thousand rows, move to Dispatchers.IO if it ever stutters
    val model = remember { AppModel(dataDir, SystemClipboard, scope) }
    var tab by remember { mutableStateOf(1) } // opens on Connections
    var status by remember { mutableStateOf<String?>(null) }
    var resetOpen by remember { mutableStateOf(false) }
    var resetFile by remember { mutableStateOf<File?>(null) }

    fun pickExport(): File? {
        val dialog = FileDialog(window, "Choose Connections.csv", FileDialog.LOAD).apply { isVisible = true }
        return dialog.file?.let { File(dialog.directory, it) }
    }
    fun import(file: File) {
        status = if (model.reset(file)) "Imported ${model.connections.size} Connections from ${file.name}" else null
    }
    fun receive(file: File) = if (model.connections.isEmpty()) import(file) else resetFile = file // later imports go through Reset

    val dropTarget = remember {
        object : DragAndDropTarget {
            override fun onDrop(event: DragAndDropEvent): Boolean {
                val file = (event.awtTransferable.getTransferData(DataFlavor.javaFileListFlavor) as? List<*>)?.firstOrNull() as? File
                    ?: return false
                receive(file)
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
                    PrimaryTabRow(selectedTabIndex = tab, modifier = Modifier.weight(1f)) {
                        Tab(tab == 0, onClick = { tab = 0 }, text = { Text("Message Template") })
                        Tab(tab == 1, onClick = { tab = 1 }, text = { Text("Connections") })
                    }
                    TextButton(onClick = { Desktop.getDesktop().open(dataDir) }) { Text("Open data folder") }
                }
                (model.error ?: status)?.let { message ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            message,
                            color = if (model.error != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = { model.error = null; status = null }) { Text("Dismiss") }
                    }
                }
                when (tab) {
                    0 -> TemplatesTab(model)
                    else -> if (model.connections.isEmpty()) {
                        Column(Modifier.fillMaxSize(), Arrangement.Center, Alignment.CenterHorizontally) {
                            Button(onClick = { pickExport()?.let(::import) }) { Text("Import Connections Export…") }
                            Text("or drop Connections.csv on this window", Modifier.padding(top = 8.dp))
                        }
                    } else {
                        ConnectionsTab(model, onReset = { resetOpen = true })
                    }
                }
            }
        }

        if (resetOpen) AlertDialog(
            onDismissRequest = { resetOpen = false },
            title = { Text("Reset the connection list?") },
            text = { Text("Either replace all Connections with a new Connections Export, or keep them and clear the ${model.messaged().size} Messaged marks. Message Templates are kept.") },
            confirmButton = {
                TextButton(onClick = { resetOpen = false; pickExport()?.let(::import) }) { Text("Choose new export…") }
                TextButton(onClick = { resetOpen = false; model.reset(); status = "All Connections are Pending again" }) { Text("Clear Messaged marks") }
            },
            dismissButton = { TextButton(onClick = { resetOpen = false }) { Text("Cancel") } },
        )
        resetFile?.let { file ->
            AlertDialog(
                onDismissRequest = { resetFile = null },
                title = { Text("Reset the connection list?") },
                text = { Text("Replace all ${model.connections.size} Connections with those of ${file.name}? The ${model.messaged().size} Messaged marks are cleared. Message Templates are kept.") },
                confirmButton = { TextButton(onClick = { resetFile = null; import(file) }) { Text("Replace") } },
                dismissButton = { TextButton(onClick = { resetFile = null }) { Text("Cancel") } },
            )
        }
    }
}

@Composable
private fun ConnectionsTab(model: AppModel, onReset: () -> Unit) {
    var messagedView by remember { mutableStateOf(false) }
    var alphabetical by remember { mutableStateOf(true) } // default on every launch
    val pendingCount = model.connections.count { it.messagedAt == null }
    val shown = if (messagedView) model.messaged() else model.pending(alphabetical)

    Column {
        Row(Modifier.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(if (messagedView) "Messaged (${model.connections.size - pendingCount})" else "Pending ($pendingCount)", fontWeight = FontWeight.Bold)
            TextButton(onClick = { messagedView = !messagedView }) {
                Text(if (messagedView) "Pending ($pendingCount)" else "Messaged (${model.connections.size - pendingCount})")
            }
            Box(Modifier.weight(1f))
            if (!messagedView) SingleChoiceSegmentedButtonRow {
                listOf("Alphabetical" to true, "Export order" to false).forEachIndexed { i, (label, value) ->
                    SegmentedButton(alphabetical == value, { alphabetical = value }, SegmentedButtonDefaults.itemShape(i, 2)) { Text(label) }
                }
            }
            OutlinedButton(onClick = onReset, Modifier.padding(start = 8.dp)) { Text("Reset") }
        }
        Box(Modifier.fillMaxSize()) {
            BoxWithConstraints {
                val templates = model.templates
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
                        items(shown, key = { it.id }) { c -> ConnectionRow(model, c, templates, columnWidth, messagedView) }
                    }
                }
            }
            SendCounter(model, Modifier.align(Alignment.BottomEnd).padding(bottom = 12.dp, end = 12.dp))
        }
    }
}

@Composable
private fun SendCounter(model: AppModel, modifier: Modifier) {
    // the windows slide with time, so recount every minute even when nothing changes
    var tick by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) { while (true) { delay(60_000); tick++ } }
    val (day, week) = remember(tick, model.connections) {
        model.messagedWithin(Duration.ofHours(24)) to model.messagedWithin(Duration.ofDays(7))
    }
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
private fun ConnectionRow(model: AppModel, c: Connection, templates: List<MessageTemplate>, columnWidth: androidx.compose.ui.unit.Dp, messagedView: Boolean) {
    val uriHandler = LocalUriHandler.current
    Column(Modifier.padding(vertical = 2.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (messagedView) Checkbox(checked = true, onCheckedChange = { model.setMessaged(c, false) })
            // LinkedIn exports members who hide their data as fully empty rows: show them, but visibly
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
                        val blocked = model.copyBlockedReason(c, t.name, lang)
                        Hint(blocked) {
                            TextButton(
                                onClick = { model.copy(c, t.name, lang) },
                                enabled = blocked == null,
                                contentPadding = PaddingValues(4.dp),
                                modifier = Modifier.defaultMinSize(minWidth = 1.dp, minHeight = 1.dp),
                            ) { Text(lang.name) }
                        }
                    }
                }
            }
        }
        model.countdowns[c.id]?.let { started ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                // from the model's start time, so scrolling the row away and back doesn't restart the bar
                var progress by remember { mutableStateOf(0f) }
                LaunchedEffect(started) {
                    while (true) withFrameMillis { progress = Duration.between(started, Instant.now()).toMillis() / COUNTDOWN_MILLIS.toFloat() }
                }
                LinearProgressIndicator(progress = { progress.coerceIn(0f, 1f) }, modifier = Modifier.weight(1f))
            TextButton(onClick = { model.cancelCountdown(c) }) { Text("Cancel") }
                TextButton(onClick = { model.validateNow(c) }) { Text("Validate now") }
            }
        }
    }
}

@Composable
private fun TemplatesTab(model: AppModel) {
    var selected by remember { mutableStateOf(model.templates.firstOrNull()?.name) }
    var language by remember { mutableStateOf(Language.EN) }
    var confirmDelete by remember { mutableStateOf(false) }
    val template = model.templates.find { it.name == selected }

    Column(Modifier.padding(top = 8.dp)) {
        model.templates.forEach { t ->
            Text(
                t.name,
                Modifier.fillMaxWidth()
                    .background(if (t.name == selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface)
                    .clickable { selected = t.name }
                    .padding(8.dp),
            )
        }
        Hint(if (model.templates.size >= 10) "You can have at most 10 Message Templates" else null) {
            TextButton(enabled = model.templates.size < 10, onClick = {
                val name = generateSequence(1) { it + 1 }.map { if (it == 1) "New template" else "New template $it" }
                    .first { model.nameError(it) == null }
                model.createTemplate(name)
                selected = name
            }) { Text("+ Add") }
        }
        if (template == null) return@Column
        HorizontalDivider()

        var name by remember(template.name) { mutableStateOf(template.name) }
        val nameError = model.nameError(name, renaming = template.name)
        Row(verticalAlignment = Alignment.CenterVertically) {
            // renamed on Enter or when leaving the field, not on every keystroke (each rename moves the folder)
            fun commitName() {
                if (name != template.name && model.renameTemplate(template.name, name) == null) selected = name
            }
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Name") },
                isError = nameError != null,
                supportingText = { nameError?.let { Text(it) } },
                singleLine = true,
                keyboardActions = KeyboardActions(onDone = { commitName() }),
                modifier = Modifier.weight(1f).onFocusChanged { if (!it.isFocused) commitName() },
            )
            TextButton(onClick = { confirmDelete = true }) { Text("Delete") }
        }

        PrimaryTabRow(selectedTabIndex = language.ordinal) {
            Language.entries.forEach { lang -> Tab(language == lang, onClick = { language = lang }, text = { Text(lang.name) }) }
        }
        val saved = template.versions[language].orEmpty()
        var value by remember(template.name, language) { mutableStateOf(TextFieldValue(saved, TextRange(saved.length))) }
        var everFocused by remember(template.name, language) { mutableStateOf(false) }
        fun edit(new: TextFieldValue) {
            value = new
            if (new.text != template.versions[language].orEmpty()) model.setText(template.name, language, new.text)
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
            label = { Text("${language.name} version") },
            modifier = Modifier.fillMaxWidth().height(180.dp).onFocusChanged { if (it.isFocused) everFocused = true },
        )
        val unknown = Regex("""\{[^{}]*}""").findAll(value.text).map { it.value }.filter { it !in PLACEHOLDERS }.toSet()
        if (unknown.isNotEmpty()) Text("Unknown placeholder: ${unknown.joinToString()}", color = MaterialTheme.colorScheme.error)
        if (template.versions.isEmpty()) Text("Write an EN or FR version to save this Message Template.", color = MaterialTheme.colorScheme.error)
        model.connections.firstOrNull()?.let { c ->
            Text("Preview for ${c.firstName} ${c.lastName}", Modifier.padding(top = 8.dp), fontWeight = FontWeight.Bold)
            Text(fillMessage(value.text, c))
        }
    }

    if (confirmDelete) AlertDialog(
        onDismissRequest = { confirmDelete = false },
        title = { Text("Delete $selected?") },
        text = { Text("Its EN and FR versions are deleted from the data folder.") },
        confirmButton = {
            TextButton(onClick = {
                confirmDelete = false
                selected?.let(model::deleteTemplate)
                selected = model.templates.firstOrNull()?.name
            }) { Text("Delete") }
        },
        dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } },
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
