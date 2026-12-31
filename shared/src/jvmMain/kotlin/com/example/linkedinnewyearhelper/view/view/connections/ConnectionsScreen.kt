package com.example.linkedinnewyearhelper.view.view.connections

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.linkedinnewyearhelper.view.uiState.ConnectionUiState
import com.example.linkedinnewyearhelper.view.uiState.ConnectionsUiState
import com.example.linkedinnewyearhelper.view.uiState.ConnectionsView
import com.example.linkedinnewyearhelper.view.view.shared.MaterialThemeOnGray
import com.example.linkedinnewyearhelper.view.view.shared.previewConnections
import com.example.linkedinnewyearhelper.view.view.shared.previewMessaged
import com.example.linkedinnewyearhelper.view.view.shared.previewTemplateNames
import com.example.linkedinnewyearhelper.view.viewmodel.ConnectionsViewModel
import linkedinnewyearhelper.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection

/** [floatingCounter]: false when the expanded sidebar shows the send counter instead. */
@Composable
fun ConnectionsScreen(viewModel: ConnectionsViewModel, onReset: () -> Unit, floatingCounter: Boolean) {
    val state by viewModel.uiState.collectAsState()
    val uriHandler = LocalUriHandler.current
    LaunchedEffect(viewModel) {
        viewModel.openedProfile.collect(uriHandler::openUri)
    }
    LaunchedEffect(viewModel) {
        viewModel.copiedMessage.collect {
            Toolkit.getDefaultToolkit().systemClipboard.setContents(
                StringSelection(it),
                null
            )
        }
    }
    ConnectionsScreenUi(
        state,
        floatingCounter,
        onShow = viewModel::show,
        onSortAlphabetically = viewModel::sortAlphabetically,
        onReset = onReset,
        onMoveFocus = viewModel::moveFocus,
        actions = RowActions(
            onFocus = viewModel::focus,
            onCopy = viewModel::copyMessage,
            onOpenProfile = viewModel::openProfile,
            onMarkPending = viewModel::markPending,
            onCancelCountdown = viewModel::cancelCountdown,
            onMarkMessaged = viewModel::markMessaged,
        ),
    )
}

@Composable
internal fun ConnectionsScreenUi(
    state: ConnectionsUiState,
    floatingCounter: Boolean,
    onShow: (ConnectionsView) -> Unit,
    onSortAlphabetically: (Boolean) -> Unit,
    onReset: () -> Unit,
    onMoveFocus: (Int) -> Unit,
    actions: RowActions,
) {
    Column {
        Row(
            Modifier.padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val labels = mapOf(
                ConnectionsView.Pending to stringResource(Res.string.connections_pending, state.pendingCount),
                ConnectionsView.Messaged to stringResource(Res.string.connections_messaged, state.messagedCount),
            )
            SingleChoiceSegmentedButtonRow {
                ConnectionsView.entries.forEachIndexed { i, v ->
                    SegmentedButton(state.view == v, { onShow(v) }, SegmentedButtonDefaults.itemShape(i, 2)) { Text(labels.getValue(v)) }
                }
            }
            Spacer(Modifier.weight(1f))
            if (state.view == ConnectionsView.Pending) SortToggle(state.alphabetical, onSortAlphabetically)
            OutlinedButton(onClick = onReset) { Text(stringResource(Res.string.connections_reset)) }
        }
        Box(Modifier.fillMaxSize()) {
            ConnectionsTable(
                rows = state.shown,
                templateNames = state.templateNames,
                view = state.view,
                focusedId = state.focusedId,
                onMoveFocus = onMoveFocus,
                actions = actions,
                // lets the last row scroll above the floating send counter
                bottomPadding = if (floatingCounter) 64.dp else 0.dp,
            )
            if (floatingCounter) SendCounter(
                state.sentLastDay,
                state.sentLastWeek,
                Modifier.align(Alignment.BottomEnd).padding(bottom = 12.dp, end = 24.dp)
            )
        }
    }
}

@Composable
private fun PreviewScreen(state: ConnectionsUiState, floatingCounter: Boolean = true) =
    MaterialThemeOnGray {
        ConnectionsScreenUi(state, floatingCounter, {}, {}, {}, {}, RowActions())
    }

@Preview
@Composable
private fun PreviewConnectionScreenEmpty() = PreviewScreen(ConnectionsUiState())

@Preview
@Composable
private fun PreviewConnectionScreenFilled() = PreviewScreen(
    ConnectionsUiState(
        shown = previewConnections.map(::ConnectionUiState),
        focusedId = previewConnections[0].id,
        pendingCount = previewConnections.size,
        messagedCount = 12,
        templateNames = previewTemplateNames,
        sentLastDay = 4,
        sentLastWeek = 12,
    )
)

@Preview
@Composable
private fun PreviewConnectionScreenMessaged() = PreviewScreen(
    ConnectionsUiState(
        view = ConnectionsView.Messaged,
        shown = previewMessaged.map(::ConnectionUiState),
        pendingCount = 7,
        messagedCount = previewMessaged.size,
        templateNames = previewTemplateNames,
        sentLastDay = 3,
        sentLastWeek = 3,
    ),
    floatingCounter = false,
)
