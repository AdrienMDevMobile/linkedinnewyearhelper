package com.example.linkedinnewyearhelper.view.view.templates

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.linkedinnewyearhelper.data.models.Language
import com.example.linkedinnewyearhelper.data.models.PLACEHOLDERS
import com.example.linkedinnewyearhelper.view.view.shared.MaterialThemeOnGray
import com.example.linkedinnewyearhelper.view.view.shared.previewTemplates
import linkedinnewyearhelper.shared.generated.resources.Res
import linkedinnewyearhelper.shared.generated.resources.templates_version
import org.jetbrains.compose.resources.stringResource

/** The placeholder buttons and the text area of one Version of a Message Template. */
@Composable
internal fun TemplateVersionTextEditor(templateName: String, language: Language, saved: String, onSetText: (String) -> Unit) {
    // the text field keeps its own buffer: it must be updated synchronously, and the uiState arrives a frame later
    var value by remember(templateName, language) { mutableStateOf(TextFieldValue(saved, TextRange(saved.length))) }
    var everFocused by remember(templateName, language) { mutableStateOf(false) }
    fun edit(new: TextFieldValue) {
        if (new.text != value.text) onSetText(new.text) // not on cursor-only moves
        value = new
    }
    Column {
        Row(Modifier.padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            PLACEHOLDERS.forEach { token ->
                OutlinedButton(onClick = {
                    // at the cursor, replacing the selection; at the end if the text area was never focused
                    val range = if (everFocused) value.selection else TextRange(value.text.length)
                    val text = value.text.replaceRange(range.min, range.max, token)
                    edit(TextFieldValue(text, TextRange(range.min + token.length)))
                }) { Text(token) }
            }
        }
        OutlinedTextField(
            value = value,
            onValueChange = ::edit,
            label = { Text(stringResource(Res.string.templates_version, language.name)) },
            modifier = Modifier.fillMaxWidth().height(180.dp).onFocusChanged { if (it.isFocused) everFocused = true },
        )
    }
}

@Preview
@Composable
private fun PreviewTemplateVersionTextEditor() = MaterialThemeOnGray {
    TemplateVersionTextEditor(
        previewTemplates[0].name,
        Language.EN,
        previewTemplates[0].versions.getValue(Language.EN),
        {})
}

@Preview
@Composable
private fun PreviewTemplateVersionTextEditorEmpty() = MaterialThemeOnGray {
    TemplateVersionTextEditor("New year", Language.FR, "", {})
}
