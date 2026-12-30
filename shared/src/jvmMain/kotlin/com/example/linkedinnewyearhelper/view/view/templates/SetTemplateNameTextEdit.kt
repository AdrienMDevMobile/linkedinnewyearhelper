package com.example.linkedinnewyearhelper.view.view.templates

import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.tooling.preview.Preview
import com.example.linkedinnewyearhelper.view.view.shared.MaterialThemeOnGray
import linkedinnewyearhelper.shared.generated.resources.Res
import linkedinnewyearhelper.shared.generated.resources.templates_name
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SetTemplateNameTextEdit(
    templateName: String,
    error: String?,
    onEditName: (String) -> Unit,
    onCommitName: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var name by remember(templateName) { mutableStateOf(templateName) }
    OutlinedTextField(
        value = name,
        onValueChange = { name = it; onEditName(it) },
        label = { Text(stringResource(Res.string.templates_name)) },
        isError = error != null,
        supportingText = { error?.let { Text(it) } },
        singleLine = true,
        keyboardActions = KeyboardActions(onDone = { onCommitName() }),
        modifier = modifier.onFocusChanged { if (!it.isFocused) onCommitName() },
    )
}

@Preview
@Composable
private fun PreviewSetTemplateNameTextEdit() = MaterialThemeOnGray {
    SetTemplateNameTextEdit("New year", null, {}, {})
}

@Preview
@Composable
private fun PreviewSetTemplateNameTextEditError() = MaterialThemeOnGray {
    SetTemplateNameTextEdit("New year", "A Message Template with this name already exists", {}, {})
}
