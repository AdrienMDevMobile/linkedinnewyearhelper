package com.example.linkedinnewyearhelper.view.view.templates

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.linkedinnewyearhelper.data.NameError
import com.example.linkedinnewyearhelper.data.models.Language
import com.example.linkedinnewyearhelper.data.models.MessageTemplate
import com.example.linkedinnewyearhelper.view.theme.focusRing
import com.example.linkedinnewyearhelper.view.uiState.TemplatesUiState
import com.example.linkedinnewyearhelper.view.view.shared.AppIcons
import com.example.linkedinnewyearhelper.view.view.shared.MaterialThemeOnGray
import com.example.linkedinnewyearhelper.view.view.shared.previewConnections
import com.example.linkedinnewyearhelper.view.view.shared.previewTemplates
import com.example.linkedinnewyearhelper.view.view.shared.text
import com.example.linkedinnewyearhelper.view.viewmodel.TemplatesViewModel
import linkedinnewyearhelper.shared.generated.resources.*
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

    Row(Modifier.fillMaxSize().padding(top = 16.dp), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
        TemplateList(state.templates, state.unknownByTemplate, template?.name, state.canAdd, onSelect, onAdd, Modifier.fillMaxHeight())
        if (template == null) {
            Column(Modifier.weight(1f).fillMaxHeight(), Arrangement.Center, Alignment.CenterHorizontally) {
                Text(stringResource(Res.string.templates_empty_title), style = MaterialTheme.typography.titleLarge)
                Text(
                    stringResource(Res.string.templates_empty_text),
                    Modifier.padding(top = 8.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            return@Row
        }
        Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                TemplateNameTextEdit(template.name, state.nameError?.text(), onEditName, onCommitName, Modifier.weight(1f))
                TextButton(
                    onClick = onAskDelete,
                    Modifier.padding(start = 8.dp, top = 8.dp).focusRing(),
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) { Text(stringResource(Res.string.templates_delete)) }
            }
            PrimaryTabRow(selectedTabIndex = state.language.ordinal) {
                Language.entries.forEach { lang ->
                    Tab(
                        state.language == lang,
                        onClick = { onSelectLanguage(lang) },
                        text = { Text(stringResource(Res.string.templates_version, lang.name)) })
                }
            }
            TemplateVersionTextEditor(
                template.name,
                state.language,
                template.versions[state.language].orEmpty(),
                onSetText,
                Modifier.weight(1f),
            )
            if (state.unknownPlaceholders.isNotEmpty()) ErrorLine(
                stringResource(Res.string.templates_unknown_placeholder, state.unknownPlaceholders.joinToString())
            )
            if (template.versions.isEmpty()) ErrorLine(stringResource(Res.string.templates_no_version))
            // hidden while the current version is empty or has an unknown placeholder
            state.preview?.takeIf { state.text.isNotEmpty() && state.unknownPlaceholders.isEmpty() }?.let { [c, message] ->
                Surface(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceContainerLow) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(stringResource(Res.string.templates_preview_for, c.firstName, c.lastName), style = MaterialTheme.typography.titleSmall)
                        Text(message, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }

    if (state.confirmDelete) TemplateDeleteAlertDialog(
        template?.name.orEmpty(),
        onDelete,
        onCancelDelete
    )
}

@Composable
private fun ErrorLine(text: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(AppIcons.Error, contentDescription = null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.error)
        Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
    }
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

private val filled = TemplatesUiState(
    templates = previewTemplates,
    selected = previewTemplates[0],
    draftName = previewTemplates[0].name,
    text = previewTemplates[0].versions.getValue(Language.EN),
    preview = previewConnections[0] to "Happy new year Ada!",
)
