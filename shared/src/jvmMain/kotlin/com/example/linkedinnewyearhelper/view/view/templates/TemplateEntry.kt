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
import androidx.compose.foundation.shape.CircleShape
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
import com.example.linkedinnewyearhelper.data.models.MessageTemplate
import com.example.linkedinnewyearhelper.view.theme.focusRing
import com.example.linkedinnewyearhelper.view.view.shared.Hint
import com.example.linkedinnewyearhelper.view.view.shared.MaterialThemeOnGray
import com.example.linkedinnewyearhelper.view.view.shared.previewTemplates
import linkedinnewyearhelper.shared.generated.resources.Res
import linkedinnewyearhelper.shared.generated.resources.templates_badge_missing
import linkedinnewyearhelper.shared.generated.resources.templates_badge_written
import linkedinnewyearhelper.shared.generated.resources.templates_unknown_placeholder
import linkedinnewyearhelper.shared.generated.resources.templates_warning_no_version
import org.jetbrains.compose.resources.stringResource

@Composable
fun TemplateEntry(template: MessageTemplate, unknown: Set<String>, selected: Boolean, onClick: () -> Unit) {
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

@Composable
private fun PreviewEntry(template: MessageTemplate, unknown: Set<String> = emptySet(), selected: Boolean = false) =
    MaterialThemeOnGray {
        // the width it gets inside TemplateList
        Box(Modifier.width(232.dp)) { TemplateEntry(template, unknown, selected) {} }
    }

@Preview
@Composable
private fun PreviewTemplateEntrySelected() = PreviewEntry(previewTemplates[0], selected = true)

@Preview
@Composable
private fun PreviewTemplateEntryOneVersion() = PreviewEntry(previewTemplates[1])

@Preview
@Composable
private fun PreviewTemplateEntryUnknownPlaceholder() = PreviewEntry(previewTemplates[2], unknown = setOf("{fistName}"))

@Preview
@Composable
private fun PreviewTemplateEntryNoVersion() = PreviewEntry(MessageTemplate("Draft", emptyMap()))

@Preview
@Composable
private fun PreviewTemplateEntryLongName() =
    PreviewEntry(MessageTemplate("A very long template name that wraps onto two lines and then gets cut", previewTemplates[0].versions))