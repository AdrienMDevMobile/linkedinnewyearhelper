@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.linkedinnewyearhelper.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.example.linkedinnewyearhelper.data.Connection
import com.example.linkedinnewyearhelper.data.Language
import com.example.linkedinnewyearhelper.data.MessageTemplate
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/** The Connections tab: Pending or Messaged list, one copy column per Message Template, and the send counter. */
@Composable
fun ConnectionsScreen(viewModel: ConnectionsViewModel, onReset: () -> Unit) {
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

private val DATE = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM)

private val FRENCH = Locale.getDefault().language == "fr"
