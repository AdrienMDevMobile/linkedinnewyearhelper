package com.example.linkedinnewyearhelper.view.view.connections

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.example.linkedinnewyearhelper.data.models.Connection
import com.example.linkedinnewyearhelper.data.models.Language
import com.example.linkedinnewyearhelper.view.uiState.ConnectionUiState
import com.example.linkedinnewyearhelper.view.uiState.ConnectionsView
import com.example.linkedinnewyearhelper.view.view.shared.Hint
import com.example.linkedinnewyearhelper.view.view.shared.MaterialThemeOnGray
import com.example.linkedinnewyearhelper.view.view.shared.previewConnections
import com.example.linkedinnewyearhelper.view.view.shared.previewMessaged
import com.example.linkedinnewyearhelper.view.view.shared.previewTemplateNames
import linkedinnewyearhelper.shared.generated.resources.Res
import linkedinnewyearhelper.shared.generated.resources.connections_column
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ConnectionsTable(
    rows: List<ConnectionUiState>,
    templateNames: List<String>,
    view: ConnectionsView,
    onCopy: (Connection, String, Language) -> Unit,
    onOpenProfile: (Connection) -> Unit,
    onMarkPending: (Connection) -> Unit,
    onCancelCountdown: (Connection) -> Unit,
    onMarkMessaged: (Connection) -> Unit,
) {
    BoxWithConstraints {
        // copy columns shrink as templates are added; the name column takes the rest
        val columnWidth =
            if (templateNames.isEmpty()) 0.dp else min(110.dp, maxWidth * 0.6f / templateNames.size)
        Column {
            Row(Modifier.padding(vertical = 4.dp)) {
                Text(stringResource(Res.string.connections_column), Modifier.weight(1f), fontWeight = FontWeight.Bold)
                templateNames.forEach { t ->
                    Hint(
                        t,
                        Modifier.width(columnWidth)
                    ) {
                        Text(
                            t,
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
                items(rows, key = { it.connection.id }) { row ->
                    ConnectionRow(
                        row = row,
                        templateNames = templateNames,
                        columnWidth = columnWidth,
                        view = view,
                        onCopy = onCopy,
                        onOpenProfile = onOpenProfile,
                        onMarkPending = onMarkPending,
                        onCancelCountdown = onCancelCountdown,
                        onMarkMessaged = onMarkMessaged,
                    )
                }
            }
        }
    }
}

@Composable
private fun PreviewTable(
    rows: List<ConnectionUiState>,
    templateNames: List<String> = previewTemplateNames,
    view: ConnectionsView = ConnectionsView.Pending,
) = MaterialThemeOnGray {
    ConnectionsTable(rows, templateNames, view, { _, _, _ -> }, {}, {}, {}, {})
}

@Preview
@Composable
private fun PreviewConnectionsTableEmpty() = PreviewTable(emptyList())

@Preview
@Composable
private fun PreviewConnectionsTableNoTemplates() =
    PreviewTable(previewConnections.map(::ConnectionUiState), templateNames = emptyList())

@Preview
@Composable
private fun PreviewConnectionsTablePending() = PreviewTable(previewConnections.map(::ConnectionUiState))

@Preview
@Composable
private fun PreviewConnectionsTableMessaged() =
    PreviewTable(previewMessaged.map(::ConnectionUiState), view = ConnectionsView.Messaged)
