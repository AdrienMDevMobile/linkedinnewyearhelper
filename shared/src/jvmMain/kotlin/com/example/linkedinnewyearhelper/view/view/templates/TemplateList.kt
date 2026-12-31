package com.example.linkedinnewyearhelper.view.view.templates

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.linkedinnewyearhelper.data.models.Language
import com.example.linkedinnewyearhelper.data.models.MAX_TEMPLATES
import com.example.linkedinnewyearhelper.data.models.MessageTemplate
import com.example.linkedinnewyearhelper.view.theme.focusRing
import com.example.linkedinnewyearhelper.view.view.shared.Hint
import com.example.linkedinnewyearhelper.view.view.shared.MaterialThemeOnGray
import com.example.linkedinnewyearhelper.view.view.shared.previewTemplates
import linkedinnewyearhelper.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun TemplateList(
    templates: List<MessageTemplate>,
    unknownByTemplate: Map<String, Set<String>>,
    selectedName: String?,
    canAdd: Boolean,
    onSelect: (String) -> Unit,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier.width(248.dp), shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(Modifier.padding(8.dp)) {
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                items(templates, key = { it.name }) { t ->
                    TemplateEntry(t, unknownByTemplate[t.name].orEmpty(), t.name == selectedName) { onSelect(t.name) }
                }
            }
            FilledTonalButton(onClick = onAdd, Modifier.fillMaxWidth().padding(top = 8.dp).focusRing(), enabled = canAdd) {
                Text(stringResource(Res.string.templates_add))
            }
            // visible text, not only a tooltip
            if (!canAdd) Text(
                stringResource(Res.string.templates_max, MAX_TEMPLATES),
                Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun TemplateEntry(template: MessageTemplate, unknown: Set<String>, selected: Boolean, onClick: () -> Unit) {
    val shape = MaterialTheme.shapes.medium
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().focusRing(shape),
        shape = shape,
        color = if (selected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent,
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(template.name, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Language.entries.forEach { VersionBadge(it, written = it in template.versions) }
                }
            }
            val warning = when {
                template.versions.isEmpty() -> stringResource(Res.string.templates_warning_no_version)
                unknown.isNotEmpty() -> stringResource(Res.string.templates_unknown_placeholder, unknown.joinToString())
                else -> null
            }
            if (warning != null) Hint(warning) {
                Box(
                    Modifier.size(8.dp).background(MaterialTheme.colorScheme.error, CircleShape)
                        .semantics { contentDescription = warning }
                )
            }
        }
    }
}

/** Filled when the Language Version is written, outlined when missing: shape, not only colour. */
@Composable
private fun VersionBadge(language: Language, written: Boolean) {
    val colors = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.extraSmall
    val text = if (written) stringResource(Res.string.templates_badge_written, language.name)
    else stringResource(Res.string.templates_badge_missing, language.name)
    Hint(text) {
        Box(
            (if (written) Modifier.background(colors.primary, shape) else Modifier.border(1.dp, colors.outline, shape))
                .height(18.dp).padding(horizontal = 5.dp)
                .semantics { contentDescription = text },
            contentAlignment = Alignment.Center,
        ) {
            Text(language.name, style = MaterialTheme.typography.labelSmall, color = if (written) colors.onPrimary else colors.onSurfaceVariant)
        }
    }
}

@Preview
@Composable
private fun PreviewTemplateList() =
    MaterialThemeOnGray {
        TemplateList(previewTemplates, mapOf("Short" to setOf("{fistName}")), previewTemplates[0].name, canAdd = true, {}, {}, Modifier.height(400.dp))
    }

@Preview
@Composable
private fun PreviewTemplateListEmpty() =
    MaterialThemeOnGray {
        TemplateList(emptyList(), emptyMap(), null, canAdd = true, {}, {}, Modifier.height(400.dp))
    }

@Preview
@Composable
private fun PreviewTemplateListCannotAdd() =
    MaterialThemeOnGray {
        TemplateList(previewTemplates, emptyMap(), previewTemplates[0].name, canAdd = false, {}, {}, Modifier.height(400.dp))
    }
