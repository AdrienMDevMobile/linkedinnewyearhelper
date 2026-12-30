@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.linkedinnewyearhelper.view.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.linkedinnewyearhelper.data.models.Language
import com.example.linkedinnewyearhelper.data.models.MAX_TEMPLATES
import com.example.linkedinnewyearhelper.data.models.MessageTemplate
import com.example.linkedinnewyearhelper.data.models.PLACEHOLDERS
import com.example.linkedinnewyearhelper.view.viewmodel.TemplatesUiState
import com.example.linkedinnewyearhelper.view.viewmodel.TemplatesViewModel

/** The Message Template tab: the list of Message Templates and the editor of the selected one. */
@Composable
fun TemplatesScreen(viewModel: TemplatesViewModel) {
    val state by viewModel.uiState.collectAsState()
    TemplatesScreenUi(
        state,
        onSelect = viewModel::select,
        onAdd = viewModel::add,
        onEditName = viewModel::editName,
        onCommitName = viewModel::commitName,
        onAskDelete = viewModel::askDelete,
        onSelectLanguage = viewModel::selectLanguage,
        onSetText = viewModel::setText,
        onDelete = viewModel::delete,
        onCancelDelete = viewModel::cancelDelete,
    )
}

@Composable
fun TemplatesScreenUi(
    state: TemplatesUiState,
    onSelect: (String) -> Unit,
    onAdd: () -> Unit,
    onEditName: (String) -> Unit,
    onCommitName: () -> Unit,
    onAskDelete: () -> Unit,
    onSelectLanguage: (Language) -> Unit,
    onSetText: (String) -> Unit,
    onDelete: () -> Unit,
    onCancelDelete: () -> Unit,
) {
    val template = state.selected

    Column(Modifier.padding(top = 8.dp)) {
        state.templates.forEach { t ->
            Text(
                t.name,
                Modifier.fillMaxWidth()
                    .background(if (t.name == template?.name) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface)
                    .clickable { onSelect(t.name) }
                    .padding(8.dp),
            )
        }
        Hint(if (state.canAdd) null else "You can have at most $MAX_TEMPLATES Message Templates") {
            TextButton(enabled = state.canAdd, onClick = onAdd) { Text("+ Add") }
        }
        if (template == null) return@Column
        HorizontalDivider()

        // text fields keep their own buffer: they must be updated synchronously, and the uiState arrives a frame later
        var name by remember(template.name) { mutableStateOf(template.name) }
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it; onEditName(it) },
                label = { Text("Name") },
                isError = state.nameError != null,
                supportingText = { state.nameError?.let { Text(it) } },
                singleLine = true,
                keyboardActions = KeyboardActions(onDone = { onCommitName() }),
                modifier = Modifier.weight(1f).onFocusChanged { if (!it.isFocused) onCommitName() },
            )
            TextButton(onClick = onAskDelete) { Text("Delete") }
        }

        PrimaryTabRow(selectedTabIndex = state.language.ordinal) {
            Language.entries.forEach { lang -> Tab(state.language == lang, onClick = { onSelectLanguage(lang) }, text = { Text(lang.name) }) }
        }
        val saved = template.versions[state.language].orEmpty()
        var value by remember(template.name, state.language) { mutableStateOf(TextFieldValue(saved, TextRange(saved.length))) }
        var everFocused by remember(template.name, state.language) { mutableStateOf(false) }
        fun edit(new: TextFieldValue) {
            if (new.text != value.text) onSetText(new.text) // not on cursor-only moves
            value = new
        }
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
            label = { Text("${state.language.name} version") },
            modifier = Modifier.fillMaxWidth().height(180.dp).onFocusChanged { if (it.isFocused) everFocused = true },
        )
        if (state.unknownPlaceholders.isNotEmpty()) Text("Unknown placeholder: ${state.unknownPlaceholders.joinToString()}", color = MaterialTheme.colorScheme.error)
        if (template.versions.isEmpty()) Text("Write an EN or FR version to save this Message Template.", color = MaterialTheme.colorScheme.error)
        state.preview?.let { (c, message) ->
            Text("Preview for ${c.firstName} ${c.lastName}", Modifier.padding(top = 8.dp), fontWeight = FontWeight.Bold)
            Text(message)
        }
    }

    if (state.confirmDelete) AlertDialog(
        onDismissRequest = onCancelDelete,
        title = { Text("Delete ${template?.name}?") },
        text = { Text("Its EN and FR versions are deleted from the data folder.") },
        confirmButton = { TextButton(onClick = onDelete) { Text("Delete") } },
        dismissButton = { TextButton(onClick = onCancelDelete) { Text("Cancel") } },
    )
}

@Composable
private fun PreviewScreen(state: TemplatesUiState) = MaterialThemeOnGray {
    TemplatesScreenUi(state, {}, {}, {}, {}, {}, {}, {}, {}, {})
}

@Preview
@Composable
private fun PreviewTemplateScreenEmpty() = PreviewScreen(TemplatesUiState())

@Preview
@Composable
private fun PreviewTemplateScreenFilled() = PreviewScreen(filled)

@Preview
@Composable
private fun PreviewTemplateScreenErrors() = PreviewScreen(
    filled.copy(
        selected = MessageTemplate("New year", emptyMap()),
        nameError = "A Message Template with this name already exists",
        unknownPlaceholders = setOf("{fistName}"),
        text = "",
    )
)

@Preview
@Composable
private fun PreviewTemplateScreenConfirmDelete() = PreviewScreen(filled.copy(confirmDelete = true))

@Preview
@Composable
private fun PreviewTemplateScreenMaxTemplates() = PreviewScreen(filled.copy(canAdd = false))

private val filled = TemplatesUiState(
    templates = previewTemplates,
    selected = previewTemplates[0],
    draftName = previewTemplates[0].name,
    text = previewTemplates[0].versions.getValue(Language.EN),
    preview = previewConnections[0] to "Happy new year Ada!",
)