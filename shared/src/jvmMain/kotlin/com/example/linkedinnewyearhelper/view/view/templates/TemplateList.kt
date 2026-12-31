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
            AddTemplateButton(canAdd, onAdd)
            // visible text, not only a tooltip
            if (!canAdd) MaxTemplatesText()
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
