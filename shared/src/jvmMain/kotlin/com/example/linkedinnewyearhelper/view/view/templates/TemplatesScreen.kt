@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.linkedinnewyearhelper.view.view.templates

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.linkedinnewyearhelper.data.models.Language
import com.example.linkedinnewyearhelper.data.models.MessageTemplate
import com.example.linkedinnewyearhelper.view.view.shared.MaterialThemeOnGray
import com.example.linkedinnewyearhelper.view.view.shared.previewConnections
import com.example.linkedinnewyearhelper.view.view.shared.previewTemplates
import com.example.linkedinnewyearhelper.view.viewmodel.TemplatesUiState
import com.example.linkedinnewyearhelper.view.viewmodel.TemplatesViewModel
import linkedinnewyearhelper.shared.generated.resources.Res
import linkedinnewyearhelper.shared.generated.resources.templates_cancel
import linkedinnewyearhelper.shared.generated.resources.templates_delete
import linkedinnewyearhelper.shared.generated.resources.templates_delete_text
import linkedinnewyearhelper.shared.generated.resources.templates_delete_title
import linkedinnewyearhelper.shared.generated.resources.templates_name
import linkedinnewyearhelper.shared.generated.resources.templates_no_version
import linkedinnewyearhelper.shared.generated.resources.templates_preview_for
import linkedinnewyearhelper.shared.generated.resources.templates_unknown_placeholder
import org.jetbrains.compose.resources.stringResource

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
        TemplateList(state.templates, template?.name, state.canAdd, onSelect, onAdd)
        if (template == null) return@Column
        HorizontalDivider()

        var name by remember(template.name) { mutableStateOf(template.name) }
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it; onEditName(it) },
                label = { Text(stringResource(Res.string.templates_name)) },
                isError = state.nameError != null,
                supportingText = { state.nameError?.let { Text(it) } },
                singleLine = true,
                keyboardActions = KeyboardActions(onDone = { onCommitName() }),
                modifier = Modifier.weight(1f).onFocusChanged { if (!it.isFocused) onCommitName() },
            )
            TextButton(onClick = onAskDelete) { Text(stringResource(Res.string.templates_delete)) }
        }

        PrimaryTabRow(selectedTabIndex = state.language.ordinal) {
            Language.entries.forEach { lang -> Tab(state.language == lang, onClick = { onSelectLanguage(lang) }, text = { Text(lang.name) }) }
        }
        TemplateVersionTextEditor(
            template.name,
            state.language,
            template.versions[state.language].orEmpty(),
            onSetText
        )
        if (state.unknownPlaceholders.isNotEmpty()) Text(stringResource(Res.string.templates_unknown_placeholder, state.unknownPlaceholders.joinToString()), color = MaterialTheme.colorScheme.error)
        if (template.versions.isEmpty()) Text(stringResource(Res.string.templates_no_version), color = MaterialTheme.colorScheme.error)
        state.preview?.let { [c, message] ->
            Text(stringResource(Res.string.templates_preview_for, c.firstName, c.lastName), Modifier.padding(top = 8.dp), fontWeight = FontWeight.Bold)
            Text(message)
        }
    }

    if (state.confirmDelete) AlertDialog(
        onDismissRequest = onCancelDelete,
        title = { Text(stringResource(Res.string.templates_delete_title, template?.name.orEmpty())) },
        text = { Text(stringResource(Res.string.templates_delete_text)) },
        confirmButton = { TextButton(onClick = onDelete) { Text(stringResource(Res.string.templates_delete)) } },
        dismissButton = { TextButton(onClick = onCancelDelete) { Text(stringResource(Res.string.templates_cancel)) } },
    )
}

@Composable
private fun PreviewScreen(state: TemplatesUiState) =
    MaterialThemeOnGray {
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