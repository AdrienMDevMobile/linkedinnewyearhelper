package com.example.linkedinnewyearhelper.view.view.templates

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.linkedinnewyearhelper.data.NameError
import com.example.linkedinnewyearhelper.data.models.Language
import com.example.linkedinnewyearhelper.data.models.MessageTemplate
import com.example.linkedinnewyearhelper.view.uiState.TemplatesUiState
import com.example.linkedinnewyearhelper.view.view.shared.MaterialThemeOnGray
import com.example.linkedinnewyearhelper.view.view.shared.previewConnections
import com.example.linkedinnewyearhelper.view.view.shared.previewTemplates
import com.example.linkedinnewyearhelper.view.viewmodel.TemplatesViewModel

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

    Row(Modifier.fillMaxSize().padding(top = 16.dp), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
        TemplateList(state.templates, state.unknownByTemplate, template?.name, state.canAdd, onSelect, onAdd, Modifier.fillMaxHeight())
        if (template == null) {
            TemplatesEmptyState(Modifier.weight(1f).fillMaxHeight())
        } else {
            TemplateEditor(
                state,
                template,
                onEditName,
                onCommitName,
                onAskDelete,
                onSelectLanguage,
                onSetText,
                Modifier.weight(1f).fillMaxHeight(),
            )
        }
    }

    if (state.confirmDelete) TemplateDeleteAlertDialog(
        template?.name.orEmpty(),
        onDelete,
        onCancelDelete
    )
}

@Composable
private fun PreviewScreen(state: TemplatesUiState) =
    MaterialThemeOnGray {
        Box(Modifier.size(1000.dp, 600.dp)) { TemplatesScreenUi(state, {}, {}, {}, {}, {}, {}, {}, {}, {}) }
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
        unknownByTemplate = mapOf("Colleagues" to setOf("{fistName}")),
        nameError = NameError.Duplicate("clients"),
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

// shared with the TemplateEditor preview
internal val filled = TemplatesUiState(
    templates = previewTemplates,
    selected = previewTemplates[0],
    draftName = previewTemplates[0].name,
    text = previewTemplates[0].versions.getValue(Language.EN),
    preview = previewConnections[0] to "Happy new year Ada!",
)
