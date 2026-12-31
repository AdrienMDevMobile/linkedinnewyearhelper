package com.example.linkedinnewyearhelper.view.view.connections

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.linkedinnewyearhelper.data.CopyBlocked
import com.example.linkedinnewyearhelper.data.models.Language
import com.example.linkedinnewyearhelper.view.theme.focusRing
import com.example.linkedinnewyearhelper.view.theme.hover
import com.example.linkedinnewyearhelper.view.view.shared.Hint
import com.example.linkedinnewyearhelper.view.view.shared.MaterialThemeOnGray
import com.example.linkedinnewyearhelper.view.view.shared.previewTemplateNames
import com.example.linkedinnewyearhelper.view.view.shared.text
import linkedinnewyearhelper.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun TemplatesColumn(
    templateColumns: TemplateColumns,
    copyBlockedReasons: Map<Pair<String, Language>, CopyBlocked>,
    focused: Boolean,
    pending: Boolean,
    rowHovered: Boolean,
    hoveredColumn: Int?,
    onHoverColumn: (Int, Boolean) -> Unit,
    onCopy: (String, Language) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    templateColumns.templateNames.forEachIndexed { i, t ->
        Box(
            Modifier.width(templateColumns.width).fillMaxHeight()
                .background(if (hoveredColumn == i && !rowHovered) colors.hover else Color.Transparent)
                .onHover { onHoverColumn(i, it) },
            contentAlignment = Alignment.Center,
        ) {
            val blocked = { lang: Language -> copyBlockedReasons[t to lang] }
            val copy = @Composable { lang: Language ->
                CopyButton(t, lang, blocked(lang), filled = focused) { onCopy(t, lang) }
            }
            when {
                templateColumns.sideBySide -> Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) { Language.entries.forEach { copy(it) } }
                focused -> Column(verticalArrangement = Arrangement.spacedBy(2.dp)) { Language.entries.forEach { copy(it) } }
                // compact Messaged rows have no focused row to copy from: markers only, no hint
                else -> LanguageMarker(Language.entries.filter { blocked(it) != null }.toSet(), hint = pending)
            }
        }
    }
}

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

@Composable
private fun LanguageMarker(blocked: Set<Language>, hint: Boolean) {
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

@Composable
//For @Previews
private fun PreviewTemplatesColumn(width: Dp, focused: Boolean) = MaterialThemeOnGray {
    Row(Modifier.height(if (focused) 76.dp else 40.dp)) {
        TemplatesColumn(
            TemplateColumns(previewTemplateNames, width),
            copyBlockedReasons = mapOf((previewTemplateNames[0] to Language.FR) to CopyBlocked.Missing(listOf("{company}"))),
            focused = focused,
            pending = true,
            rowHovered = false,
            hoveredColumn = null,
            onHoverColumn = { _, _ -> },
            onCopy = { _, _ -> },
        )
    }
}

@Preview
@Composable
private fun PreviewTemplatesColumnSideBySide() = PreviewTemplatesColumn(140.dp, focused = false)

@Preview
@Composable
private fun PreviewTemplatesColumnFocused() = PreviewTemplatesColumn(64.dp, focused = true)

@Preview
@Composable
private fun PreviewTemplatesColumnCompact() = PreviewTemplatesColumn(64.dp, focused = false)