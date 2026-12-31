@file:OptIn(ExperimentalComposeUiApi::class)

package com.example.linkedinnewyearhelper.view.view.connections

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.linkedinnewyearhelper.data.CopyBlocked
import com.example.linkedinnewyearhelper.data.models.Connection
import com.example.linkedinnewyearhelper.data.models.Language
import com.example.linkedinnewyearhelper.view.theme.focusRing
import com.example.linkedinnewyearhelper.view.theme.hover
import com.example.linkedinnewyearhelper.view.uiState.ConnectionUiState
import com.example.linkedinnewyearhelper.view.uiState.ConnectionsView
import com.example.linkedinnewyearhelper.view.view.shared.MaterialThemeOnGray
import com.example.linkedinnewyearhelper.view.view.shared.previewConnections
import com.example.linkedinnewyearhelper.view.view.shared.previewMessaged
import com.example.linkedinnewyearhelper.view.view.shared.previewTemplateNames
import java.time.Instant

internal class RowActions(
    val onFocus: (Connection) -> Unit = {},
    val onCopy: (Connection, String, Language) -> Unit = { _, _, _ -> },
    val onOpenProfile: (Connection) -> Unit = {},
    val onMarkPending: (Connection) -> Unit = {},
    val onCancelCountdown: (Connection) -> Unit = {},
    val onMarkMessaged: (Connection) -> Unit = {},
)

/** Layout shared by the header and every row. */
internal class TemplateColumns(val templateNames: List<String>, val width: Dp) {
    val sideBySide = sideBySide(width)
}

private val COUNTDOWN_MIN = 360.dp

internal fun Modifier.onHover(onChange: (Boolean) -> Unit) =
    onPointerEvent(PointerEventType.Enter) { onChange(true) }.onPointerEvent(PointerEventType.Exit) { onChange(false) }

@Composable
internal fun ConnectionRow(
    row: ConnectionUiState,
    index: Int,
    templateColumns: TemplateColumns,
    view: ConnectionsView,
    focused: Boolean,
    hoveredColumn: Int?,
    onHoverColumn: (Int, Boolean) -> Unit,
    actions: RowActions,
) {
    val [connection, countdownStarted, copyBlockedReasons] = row
    val pending = view == ConnectionsView.Pending
    val messaged = view == ConnectionsView.Messaged
    val colors = MaterialTheme.colorScheme
    var hovered by remember { mutableStateOf(false) }
    val background = when {
        focused -> colors.secondaryContainer
        index % 2 == 0 -> colors.surfaceContainerLowest
        else -> colors.surfaceContainer
    }
    val primary = colors.primary
    Row(
        Modifier.fillMaxWidth()
            .height(if (messaged) 52.dp else if (focused) 76.dp else 40.dp)
            .background(background)
            .background(if (hovered) colors.hover else Color.Transparent)
            .then(if (focused) Modifier.drawBehind { drawRect(primary, size = Size(4.dp.toPx(), size.height)) } else Modifier)
            .onHover { hovered = it }
            .then(if (pending) Modifier.pointerInput(connection) { detectTapGestures { actions.onFocus(connection) } } else Modifier),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(Modifier.weight(1f).padding(start = if (pending) 16.dp else 4.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            if (messaged) Checkbox(checked = true, onCheckedChange = { actions.onMarkPending(connection) }, Modifier.focusRing())
            val openProfile = {
                if (pending) actions.onFocus(connection)
                actions.onOpenProfile(connection)
            }
            Column {
                ConnectionInfosUi(connection, focused, openProfile)
                connection.messagedAt?.let { ConnectionMessagedAtText(it) }
            }
        }
        val templatesNames = templateColumns.templateNames
        if (pending && countdownStarted != null && templatesNames.isNotEmpty()) Countdown(
            countdownStarted,
            compact = !focused,
            onCancel = { actions.onCancelCountdown(connection) },
            onValidate = { actions.onMarkMessaged(connection) },
            Modifier.width(maxOf(templateColumns.width * templatesNames.size, COUNTDOWN_MIN)),
        )
        else TemplatesColumn(templateColumns, copyBlockedReasons, focused, pending, hovered, hoveredColumn, onHoverColumn) { t, lang ->
            actions.onCopy(connection, t, lang)
        }
    }
}

@Composable
//For @Previews only
private fun PreviewRow(
    row: ConnectionUiState = ConnectionUiState(previewConnections[0]),
    focused: Boolean = false,
    view: ConnectionsView = ConnectionsView.Pending,
    width: Dp = 140.dp,
    index: Int = 0,
) = MaterialThemeOnGray {
    Box(Modifier.width(800.dp)) {
        ConnectionRow(row, index, TemplateColumns(previewTemplateNames, width), view, focused, null, { _, _ -> }, RowActions())
    }
}

@Preview
@Composable
private fun PreviewConnectionRowSideBySide() = PreviewRow()

@Preview
@Composable
private fun PreviewConnectionRowFocused() = PreviewRow(focused = true)

@Preview
@Composable
private fun PreviewConnectionRowCompact() = PreviewRow(width = 64.dp, index = 1)

@Preview
@Composable
private fun PreviewConnectionRowCompactFocused() = PreviewRow(focused = true, width = 64.dp)

@Preview
@Composable
private fun PreviewConnectionRowCountdown() =
    PreviewRow(ConnectionUiState(previewConnections[1], countdownStarted = Instant.now()))

@Preview
@Composable
private fun PreviewConnectionRowMessaged() =
    PreviewRow(ConnectionUiState(previewMessaged[0]), view = ConnectionsView.Messaged)

@Preview
@Composable
private fun PreviewConnectionRowDisabled() = PreviewRow(
    ConnectionUiState(
        previewConnections[0],
        copyBlockedReasons = mapOf(("New year" to Language.FR) to CopyBlocked.Missing(listOf("{company}"))),
    ),
    focused = true,
)
