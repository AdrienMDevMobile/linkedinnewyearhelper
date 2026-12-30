@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.linkedinnewyearhelper.view.view

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.example.linkedinnewyearhelper.data.models.Connection
import com.example.linkedinnewyearhelper.data.models.Language
import com.example.linkedinnewyearhelper.data.models.MessageTemplate
import com.example.linkedinnewyearhelper.view.viewmodel.ConnectionsUiState
import com.example.linkedinnewyearhelper.view.viewmodel.ConnectionsViewModel

/** The Connections tab: Pending or Messaged list, one copy column per Message Template, and the send counter. */
@Composable
fun ConnectionsScreen(viewModel: ConnectionsViewModel, onReset: () -> Unit) {
    val state by viewModel.uiState.collectAsState()
    ConnectionsScreenUi(
        state,
        onShowMessaged = viewModel::showMessaged,
        onSortAlphabetically = viewModel::sortAlphabetically,
        onReset = onReset,
        blockedReason = viewModel::blockedReason,
        onCopy = viewModel::copy,
        onMarkPending = viewModel::markPending,
        onCancelCountdown = viewModel::cancelCountdown,
        onMarkMessaged = viewModel::markMessaged,
    )
}

@Composable
fun ConnectionsScreenUi(
    state: ConnectionsUiState,
    onShowMessaged: (Boolean) -> Unit,
    onSortAlphabetically: (Boolean) -> Unit,
    onReset: () -> Unit,
    blockedReason: (Connection, MessageTemplate, Language) -> String?,
    onCopy: (Connection, MessageTemplate, Language) -> Unit,
    onMarkPending: (Connection) -> Unit,
    onCancelCountdown: (Connection) -> Unit,
    onMarkMessaged: (Connection) -> Unit,
) {
    Column {
        Row(Modifier.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                if (state.messagedView) "Messaged (${state.messagedCount})" else "Pending (${state.pendingCount})",
                fontWeight = FontWeight.Bold
            )
            TextButton(onClick = { onShowMessaged(!state.messagedView) }) {
                Text(if (state.messagedView) "Pending (${state.pendingCount})" else "Messaged (${state.messagedCount})")
            }
            Box(Modifier.weight(1f))
            if (!state.messagedView) SingleChoiceSegmentedButtonRow {
                listOf(
                    "Alphabetical" to true,
                    "Export order" to false
                ).forEachIndexed { i, (label, value) ->
                    SegmentedButton(
                        state.alphabetical == value,
                        { onSortAlphabetically(value) },
                        SegmentedButtonDefaults.itemShape(i, 2)
                    ) { Text(label) }
                }
            }
            OutlinedButton(onClick = onReset, Modifier.padding(start = 8.dp)) { Text("Reset") }
        }
        Box(Modifier.fillMaxSize()) {
            BoxWithConstraints {
                val templates = state.templates
                // copy columns shrink as templates are added; the name column takes the rest
                val columnWidth =
                    if (templates.isEmpty()) 0.dp else min(110.dp, maxWidth * 0.6f / templates.size)
                Column {
                    Row(Modifier.padding(vertical = 4.dp)) {
                        Text("Connection", Modifier.weight(1f), fontWeight = FontWeight.Bold)
                        templates.forEach { t ->
                            Hint(
                                t.name,
                                Modifier.width(columnWidth)
                            ) {
                                Text(
                                    t.name,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    HorizontalDivider()
                    // bottom padding lets the last row scroll above the floating send counter
                    LazyColumn(contentPadding = PaddingValues(bottom = 64.dp)) {
                        items(state.shown, key = { it.id }) { c ->
                            ConnectionRow(
                                c,
                                templates,
                                columnWidth,
                                state.messagedView,
                                state.countdowns[c.id],
                                blockedReason,
                                onCopy,
                                onMarkPending,
                                onCancelCountdown,
                                onMarkMessaged,
                            )
                        }
                    }
                }
            }
            SendCounter(
                state.sentLastDay,
                state.sentLastWeek,
                Modifier.align(Alignment.BottomEnd).padding(bottom = 12.dp, end = 12.dp)
            )
        }
    }
}

@Composable
private fun PreviewScreen(state: ConnectionsUiState) = MaterialThemeOnGray {
    ConnectionsScreenUi(state, {}, {}, {}, noBlock, { _, _, _ -> }, {}, {}, {})
}

@Preview
@Composable
private fun PreviewConnectionScreenEmpty() = PreviewScreen(ConnectionsUiState())

@Preview
@Composable
private fun PreviewConnectionScreenFilled() = PreviewScreen(
    ConnectionsUiState(
        shown = previewConnections,
        pendingCount = previewConnections.size,
        messagedCount = 12,
        templates = previewTemplates,
        sentLastDay = 4,
        sentLastWeek = 12,
    )
)

@Preview
@Composable
private fun PreviewConnectionScreenMessaged() = PreviewScreen(
    ConnectionsUiState(
        messagedView = true,
        shown = previewMessaged,
        pendingCount = 7,
        messagedCount = previewMessaged.size,
        templates = previewTemplates,
        sentLastDay = 3,
        sentLastWeek = 3,
    )
)
