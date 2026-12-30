package com.example.linkedinnewyearhelper.view.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Checkbox
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.linkedinnewyearhelper.data.models.Connection
import com.example.linkedinnewyearhelper.data.models.Language
import com.example.linkedinnewyearhelper.view.uiState.ConnectionUiState
import com.example.linkedinnewyearhelper.view.uiState.ConnectionsView
import com.example.linkedinnewyearhelper.view.viewmodel.COUNTDOWN_MILLIS
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlin.collections.forEach

@Composable
internal fun ConnectionRow(
    row: ConnectionUiState,
    templateNames: List<String>,
    columnWidth: Dp,
    view: ConnectionsView,
    onCopy: (Connection, String, Language) -> Unit,
    onMarkPending: (Connection) -> Unit,
    onCancelCountdown: (Connection) -> Unit,
    onMarkMessaged: (Connection) -> Unit,
) {
    val (connection, countdownStarted, copyBlockedReasons) = row
    val uriHandler = LocalUriHandler.current
    Column(Modifier.padding(vertical = 2.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (view == ConnectionsView.Messaged) Checkbox(
                checked = true,
                onCheckedChange = { onMarkPending(connection) })
            // imports drop nameless rows, but a connections.csv saved before that can still hold some
            val label =
                listOf("${connection.firstName} ${connection.lastName}".trim(), connection.company).filter { it.isNotBlank() }
                    .joinToString(" · ")
                    .ifEmpty { "(no name in the Connections Export)" }
            Column(Modifier.weight(1f)) {
                if (connection.url.isBlank()) Text(label)
                else Text(
                    label,
                    color = MaterialTheme.colorScheme.primary,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.clickable { uriHandler.openUri(connection.url) },
                )
                connection.messagedAt?.let {
                    Text(
                        "Messaged " + DATE.format(it.atZone(ZoneId.systemDefault())),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            templateNames.forEach { t ->
                Row(Modifier.width(columnWidth)) {
                    Language.entries.forEach { lang ->
                        val reason = copyBlockedReasons[t to lang]
                        Hint(reason) {
                            TextButton(
                                onClick = { onCopy(connection, t, lang) },
                                enabled = reason == null,
                                contentPadding = PaddingValues(4.dp),
                                modifier = Modifier.defaultMinSize(
                                    minWidth = 1.dp,
                                    minHeight = 1.dp
                                ),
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
                    while (true) withFrameMillis {
                        progress = Duration.between(started, Instant.now())
                            .toMillis() / COUNTDOWN_MILLIS.toFloat()
                    }
                }
                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = { onCancelCountdown(connection) }) { Text("Cancel") }
                TextButton(onClick = { onMarkMessaged(connection) }) { Text("Validate now") }
            }
        }
    }
}

private val DATE = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM)

@Composable
private fun PreviewRow(
    templateNames: List<String>,
    row: ConnectionUiState = ConnectionUiState(previewConnections[0]),
    view: ConnectionsView = ConnectionsView.Pending,
) = MaterialThemeOnGray {
    ConnectionRow(row, templateNames, 110.dp, view, { _, _, _ -> }, {}, {}, {})
}

@Preview
@Composable
private fun PreviewConnectionRowCountdown() = PreviewRow(previewTemplateNames.take(1), ConnectionUiState(previewConnections[0], countdownStarted = Instant.now()))

@Preview
@Composable
private fun PreviewConnectionRowMessaged() =
    PreviewRow(previewTemplateNames.take(1), ConnectionUiState(previewMessaged[0]), ConnectionsView.Messaged)

@Preview
@Composable
private fun PreviewConnectionRowNoName() =
    PreviewRow(previewTemplateNames.take(1), ConnectionUiState(Connection(4, "", "", "", "", null)))

@Preview
@Composable
private fun PreviewConnectionRowWithOneTemplate() = PreviewRow(previewTemplateNames.take(1))

@Preview
@Composable
private fun PreviewConnectionRowWithThreeTemplates() = PreviewRow(previewTemplateNames)

@Preview
@Composable
private fun PreviewConnectionRowWithOneTemplateDisabled() =
    PreviewRow(
        previewTemplateNames.take(1),
        ConnectionUiState(
            previewConnections[0],
            copyBlockedReasons = Language.entries.associate { ("New year" to it) to "Missing company" },
        ),
    )