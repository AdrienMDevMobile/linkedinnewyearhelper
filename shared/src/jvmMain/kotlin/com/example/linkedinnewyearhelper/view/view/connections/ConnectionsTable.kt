package com.example.linkedinnewyearhelper.view.view.connections

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalScrollbarStyle
import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollbarAdapter
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.linkedinnewyearhelper.view.theme.focusRing
import com.example.linkedinnewyearhelper.view.theme.hover
import com.example.linkedinnewyearhelper.view.uiState.ConnectionUiState
import com.example.linkedinnewyearhelper.view.uiState.ConnectionsView
import com.example.linkedinnewyearhelper.view.view.shared.Hint
import com.example.linkedinnewyearhelper.view.view.shared.MaterialThemeOnGray
import com.example.linkedinnewyearhelper.view.view.shared.previewConnections
import com.example.linkedinnewyearhelper.view.view.shared.previewMessaged
import com.example.linkedinnewyearhelper.view.view.shared.previewTemplateNames
import linkedinnewyearhelper.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import java.time.Instant

@Composable
internal fun ConnectionsTable(
    rows: List<ConnectionUiState>,
    templateNames: List<String>,
    view: ConnectionsView,
    focusedId: Int?,
    onMoveFocus: (Int) -> Unit,
    actions: RowActions,
    bottomPadding: Dp = 0.dp,
) {
    val listState = rememberLazyListState()
    val focusRequester = remember { FocusRequester() }
    var hoveredColumn by remember { mutableStateOf<Int?>(null) }
    // like the web's :focus-visible: the ring shows when Tab brings focus here, not after a click on a row
    var focusedByClick by remember { mutableStateOf(false) }
    val pending = view == ConnectionsView.Pending
    val onHoverColumn = { i: Int, entered: Boolean -> if (entered) hoveredColumn = i else if (hoveredColumn == i) hoveredColumn = null }
    val rowActions = RowActions(
        onFocus = { c ->
            focusedByClick = true
            focusRequester.requestFocus()
            actions.onFocus(c)
        },
        onCopy = actions.onCopy,
        onOpenProfile = actions.onOpenProfile,
        onMarkPending = actions.onMarkPending,
        onCancelCountdown = actions.onCancelCountdown,
        onMarkMessaged = actions.onMarkMessaged,
    )

    LaunchedEffect(focusedId) {
        // scroll the focused row into view, measured once it has grown to 76 dp
        withFrameMillis {}
        val index = rows.indexOfFirst { it.connection.id == focusedId }
        if (index < 0) return@LaunchedEffect
        val info = listState.layoutInfo
        val item = info.visibleItemsInfo.find { it.index == index }
        val below = item?.let { it.offset + it.size - (info.viewportEndOffset - info.afterContentPadding) } ?: 0
        when {
            item == null || item.offset < 0 -> listState.animateScrollToItem(index)
            below > 0 -> listState.animateScrollBy(below.toFloat())
        }
    }

    val shape = MaterialTheme.shapes.medium
    val scrollbar = LocalScrollbarStyle.current.thickness
    BoxWithConstraints {
        val templateColumns = TemplateColumns(templateNames, templateColumnWidth(maxWidth - 2.dp - scrollbar, templateNames.size))
        Surface(
            Modifier.fillMaxSize()
                // a cell removed under the pointer (copy turns it into the countdown) may never send Exit
                .onHover { if (!it) hoveredColumn = null }
                .focusRing(shape, visible = !focusedByClick)
                .onFocusChanged { if (!it.isFocused) focusedByClick = false }
                .onPreviewKeyEvent { e ->
                    val by = when (e.key) {
                        Key.DirectionUp -> -1
                        Key.DirectionDown -> 1
                        else -> return@onPreviewKeyEvent false
                    }
                    if (e.type == KeyEventType.KeyDown) onMoveFocus(by)
                    true
                }
                .focusRequester(focusRequester)
                .focusable(enabled = pending),
            shape = shape,
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Row {
                Column(Modifier.weight(1f)) {
                    Header(templateColumns, hoveredColumn, onHoverColumn)
                    LazyColumn(Modifier.weight(1f), listState, contentPadding = PaddingValues(bottom = bottomPadding)) {
                        itemsIndexed(rows, key = { _, r -> r.connection.id }) { i, row ->
                            ConnectionRow(
                                row, i, templateColumns, view,
                                focused = row.connection.id == focusedId,
                                hoveredColumn = hoveredColumn,
                                onHoverColumn = onHoverColumn,
                                actions = rowActions,
                            )
                        }
                    }
                }
                VerticalScrollbar(rememberScrollbarAdapter(listState), Modifier.fillMaxHeight())
            }
        }
    }
}

@Composable
private fun Header(templateColumns: TemplateColumns, hoveredColumn: Int?, onHoverColumn: (Int, Boolean) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val style = MaterialTheme.typography.labelMedium.copy(hyphens = Hyphens.Auto)
    Row(
        Modifier.fillMaxWidth().height(IntrinsicSize.Min).heightIn(min = 40.dp).background(colors.surfaceContainerHigh),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            stringResource(Res.string.connections_column),
            Modifier.weight(1f).padding(horizontal = 16.dp),
            style = style,
            color = colors.onSurfaceVariant,
        )
        templateColumns.templateNames.forEachIndexed { i, t ->
            Hint(
                t,
                Modifier.width(templateColumns.width).fillMaxHeight()
                    .background(if (hoveredColumn == i) colors.hover else Color.Transparent)
                    .onHover { onHoverColumn(i, it) },
            ) {
                Text(
                    t,
                    Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    style = style,
                    color = colors.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
//for @Previews
private fun PreviewTable(
    rows: List<ConnectionUiState>,
    templateNames: List<String> = previewTemplateNames,
    view: ConnectionsView = ConnectionsView.Pending,
    width: Dp = 900.dp,
    tabFocused: Boolean = false,
) = MaterialThemeOnGray {
    val focusManager = LocalFocusManager.current
    // what a Tab press does: the table is the first tab stop
    if (tabFocused) LaunchedEffect(Unit) { focusManager.moveFocus(FocusDirection.Next) }
    BoxWithConstraints(Modifier.width(width).height(400.dp)) {
        ConnectionsTable(rows, templateNames, view, rows.firstOrNull()?.connection?.id.takeIf { view == ConnectionsView.Pending }, {}, RowActions())
    }
}

private val tenTemplates = (1..10).map { "Template $it" }

@Preview
@Composable
private fun PreviewConnectionsTableEmpty() = PreviewTable(emptyList())

@Preview
@Composable
private fun PreviewConnectionsTableNoTemplates() =
    PreviewTable(previewConnections.map(::ConnectionUiState), templateNames = emptyList())

@Preview
@Composable
//also previews for the requirement PreviewConnectionsTableWithoutFocusRing
private fun PreviewConnectionsTablePending() = PreviewTable(previewConnections.map(::ConnectionUiState))

@Preview
@Composable
//only visible in interactive mode
private fun PreviewConnectionsTableWithFocusRing() = PreviewTable(previewConnections.map(::ConnectionUiState), tabFocused = true)

@Preview
@Composable
private fun PreviewConnectionsTableCompact() = PreviewTable(
    previewConnections.mapIndexed { i, c -> ConnectionUiState(c, countdownStarted = if (i == 1) Instant.now() else null) },
    templateNames = tenTemplates,
)

@Preview
@Composable
private fun PreviewConnectionsTableMessaged() =
    PreviewTable(previewMessaged.map(::ConnectionUiState), view = ConnectionsView.Messaged)
