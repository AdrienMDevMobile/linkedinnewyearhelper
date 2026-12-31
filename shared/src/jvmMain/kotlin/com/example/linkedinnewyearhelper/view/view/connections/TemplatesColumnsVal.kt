package com.example.linkedinnewyearhelper.view.view.connections

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Layout shared by the header and every row. */
internal class TemplateColumns(val templateNames: List<String>, val width: Dp) {
    val sideBySide = sideBySide(width)
}

private val CONNECTION_COLUMN_MIN = 280.dp

/** Each template column's width: what the Connection column leaves, split evenly, clamped to 56–180 dp. */
internal fun templateColumnWidth(available: Dp, templates: Int): Dp =
    if (templates == 0) 0.dp else ((available - CONNECTION_COLUMN_MIN) / templates).coerceIn(56.dp, 180.dp)

/** EN | FR fit side by side on every row; otherwise the table is in compact mode. */
internal fun sideBySide(columnWidth: Dp) = columnWidth >= 112.dp
