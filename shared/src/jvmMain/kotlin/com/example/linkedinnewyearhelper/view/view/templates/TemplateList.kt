package com.example.linkedinnewyearhelper.view.view.templates

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.linkedinnewyearhelper.data.models.MAX_TEMPLATES
import com.example.linkedinnewyearhelper.data.models.MessageTemplate
import com.example.linkedinnewyearhelper.view.view.shared.Hint
import com.example.linkedinnewyearhelper.view.view.shared.MaterialThemeOnGray
import com.example.linkedinnewyearhelper.view.view.shared.previewTemplates
import linkedinnewyearhelper.shared.generated.resources.Res
import linkedinnewyearhelper.shared.generated.resources.templates_add
import linkedinnewyearhelper.shared.generated.resources.templates_max
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun TemplateList(
    templates: List<MessageTemplate>,
    selectedName: String?,
    canAdd: Boolean,
    onSelect: (String) -> Unit,
    onAdd: () -> Unit,
) {
    Column {
        templates.forEach { t ->
            Text(
                t.name,
                Modifier.fillMaxWidth()
                    .background(if (t.name == selectedName) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface)
                    .clickable { onSelect(t.name) }
                    .padding(8.dp),
            )
        }
        Hint(if (canAdd) null else stringResource(Res.string.templates_max, MAX_TEMPLATES)) {
            TextButton(
                enabled = canAdd,
                onClick = onAdd
            ) { Text(stringResource(Res.string.templates_add)) }
        }
    }
}

@Preview
@Composable
private fun PreviewTemplateList() =
    MaterialThemeOnGray {
        TemplateList(
            previewTemplates,
            previewTemplates[0].name,
            canAdd = true,
            {},
            {})
    }

@Preview
@Composable
private fun PreviewTemplateListEmpty() =
    MaterialThemeOnGray {
        TemplateList(emptyList(), null, canAdd = true, {}, {})
    }

@Preview
@Composable
private fun PreviewTemplateListCannotAdd() =
    MaterialThemeOnGray {
        TemplateList(
            previewTemplates,
            previewTemplates[0].name,
            canAdd = false,
            {},
            {})
    }
