@file:OptIn(ExperimentalComposeUiApi::class)

package com.example.linkedinnewyearhelper.view.view.connections

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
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
import com.example.linkedinnewyearhelper.view.view.shared.Hint
import com.example.linkedinnewyearhelper.view.view.shared.MaterialThemeOnGray
import com.example.linkedinnewyearhelper.view.view.shared.previewConnections
import com.example.linkedinnewyearhelper.view.view.shared.previewMessaged
import com.example.linkedinnewyearhelper.view.view.shared.previewTemplateNames
import com.example.linkedinnewyearhelper.view.view.shared.text
import linkedinnewyearhelper.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/** What a row can do; the table passes the ViewModel's functions. */
internal class RowActions(
    val onFocus: (Connection) -> Unit = {},
    val onCopy: (Connection, String, Language) -> Unit = { _, _, _ -> },
    val onOpenProfile: (Connection) -> Unit = {},
    val onMarkPending: (Connection) -> Unit = {},
    val onCancelCountdown: (Connection) -> Unit = {},
    val onMarkMessaged: (Connection) -> Unit = {},
)

/** Layout shared by the header and every row. */
internal class Columns(val templateNames: List<String>, val width: Dp) {
    val sideBySide = sideBySide(width)
}

private val COUNTDOWN_MIN = 360.dp // the countdown takes room from the Connection cell when the template cells are narrower

internal fun Modifier.onHover(onChange: (Boolean) -> Unit) =
    onPointerEvent(PointerEventType.Enter) { onChange(true) }.onPointerEvent(PointerEventType.Exit) { onChange(false) }

@Composable
internal fun ConnectionRow(
    row: ConnectionUiState,
    index: Int,
    columns: Columns,
    view: ConnectionsView,
    focused: Boolean,
    hoveredColumn: Int?,
    onHoverColumn: (Int, Boolean) -> Unit,
    actions: RowActions,
) {
    val [connection, countdownStarted, copyBlockedReasons] = row
    val pending = view == ConnectionsView.Pending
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
            .height(if (!pending) 52.dp else if (focused) 76.dp else 40.dp)
            .background(background)
            .background(if (hovered) colors.hover else Color.Transparent)
            .then(if (focused) Modifier.drawBehind { drawRect(primary, size = Size(4.dp.toPx(), size.height)) } else Modifier)
            .onHover { hovered = it }
            // a tap, not a clickable: rows are not tab stops; buttons and links inside consume their own taps
            .then(if (pending) Modifier.pointerInput(connection) { detectTapGestures { actions.onFocus(connection) } } else Modifier),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(Modifier.weight(1f).padding(start = if (pending) 16.dp else 4.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            if (!pending) Checkbox(checked = true, onCheckedChange = { actions.onMarkPending(connection) }, Modifier.focusRing())
            val openProfile = {
                if (pending) actions.onFocus(connection)
                actions.onOpenProfile(connection)
            }
            Column {
                if (focused) {
                    Name(connection, MaterialTheme.typography.titleMedium, openProfile)
                    Text(
                        listOf(connection.position, connection.company).filter { it.isNotBlank() }.joinToString(" · "),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSecondaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                } else Row {
                    Name(connection, MaterialTheme.typography.bodyMedium, openProfile)
                    if (connection.company.isNotBlank() && hasName(connection)) Text(
                        " · ${connection.company}",
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                connection.messagedAt?.let {
                    Text(
                        stringResource(Res.string.messaged_at, DATE.format(it.atZone(ZoneId.systemDefault()))),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        }
        val names = columns.templateNames
        if (pending && countdownStarted != null && names.isNotEmpty()) Countdown(
            countdownStarted,
            compact = !focused,
            onCancel = { actions.onCancelCountdown(connection) },
            onValidate = { actions.onMarkMessaged(connection) },
            Modifier.width(maxOf(columns.width * names.size, COUNTDOWN_MIN)),
        )
        else names.forEachIndexed { i, t ->
            Box(
                Modifier.width(columns.width).fillMaxHeight()
                    // the hovered row already paints its own cell: the crossing is painted once
                    .background(if (hoveredColumn == i && !hovered) colors.hover else Color.Transparent)
                    .onHover { onHoverColumn(i, it) },
                contentAlignment = Alignment.Center,
            ) {
                val blocked = { lang: Language -> copyBlockedReasons[t to lang] }
                val copy = @Composable { lang: Language ->
                    CopyButton(t, lang, blocked(lang), filled = focused) { actions.onCopy(connection, t, lang) }
                }
                when {
                    columns.sideBySide -> Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) { Language.entries.forEach { copy(it) } }
                    focused -> Column(verticalArrangement = Arrangement.spacedBy(2.dp)) { Language.entries.forEach { copy(it) } }
                    // compact Messaged rows have no focused row to copy from: markers only, no hint
                    else -> Marker(Language.entries.filter { blocked(it) != null }.toSet(), hint = pending)
                }
            }
        }
    }
}

@Composable
private fun Name(connection: Connection, style: TextStyle, onOpenProfile: () -> Unit) {
    // imports drop nameless rows, but a connections.csv saved before that can still hold some
    // TBL-18: the no-name label only when there is no company either
    val noName = stringResource(Res.string.connection_no_name)
    val name = "${connection.firstName} ${connection.lastName}".trim().ifEmpty { connection.company.ifBlank { noName } }
    if (connection.url.isBlank()) Hint(stringResource(Res.string.connection_no_url)) {
        Text(name, style = style, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
    else Text(
        name,
        Modifier.focusRing(MaterialTheme.shapes.extraSmall).pointerHoverIcon(PointerIcon.Hand).clickable(onClick = onOpenProfile),
        style = style,
        color = MaterialTheme.colorScheme.primary,
        textDecoration = TextDecoration.Underline,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

private fun hasName(c: Connection) = "${c.firstName}${c.lastName}".isNotBlank()

@Composable
private fun CopyButton(template: String, language: Language, blocked: CopyBlocked?, filled: Boolean, onClick: () -> Unit) {
    val shape = MaterialTheme.shapes.small
    // M3 would pad 28 dp buttons to 48 dp: the rows are 40 dp
    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 0.dp) {
        Hint(blocked?.text()) {
            val modifier = Modifier.focusRing(shape).height(if (filled) 36.dp else 28.dp).widthIn(max = 48.dp)
                .semantics { contentDescription = "$template ${language.name}" }
            val padding = PaddingValues(horizontal = 8.dp)
            val label = @Composable { Text(language.name, style = MaterialTheme.typography.labelMedium) }
            if (filled) Button(onClick, modifier, enabled = blocked == null, shape = shape, contentPadding = padding) { label() }
            else OutlinedButton(onClick, modifier, enabled = blocked == null, shape = shape, contentPadding = padding) { label() }
        }
    }
}

/** Compact mode on rows that are not focused: "EN FR", a language that can't be copied struck through. */
@Composable
private fun Marker(blocked: Set<Language>, hint: Boolean) {
    Hint(if (hint) stringResource(Res.string.copy_select_row_hint) else null) {
        Row(
            Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.extraSmall)
                .padding(horizontal = 4.dp, vertical = 1.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Language.entries.forEach {
                Text(
                    it.name,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textDecoration = if (it in blocked) TextDecoration.LineThrough else null,
                )
            }
        }
    }
}

private val DATE = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM)

@Composable
private fun PreviewRow(
    row: ConnectionUiState = ConnectionUiState(previewConnections[0]),
    focused: Boolean = false,
    view: ConnectionsView = ConnectionsView.Pending,
    width: Dp = 140.dp,
    index: Int = 0,
) = MaterialThemeOnGray {
    Box(Modifier.width(800.dp)) {
        ConnectionRow(row, index, Columns(previewTemplateNames, width), view, focused, null, { _, _ -> }, RowActions())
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
