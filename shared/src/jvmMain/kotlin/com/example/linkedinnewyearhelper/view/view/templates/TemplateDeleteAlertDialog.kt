package com.example.linkedinnewyearhelper.view.view.templates

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.linkedinnewyearhelper.view.view.shared.MaterialThemeOnGray
import linkedinnewyearhelper.shared.generated.resources.Res
import linkedinnewyearhelper.shared.generated.resources.templates_cancel
import linkedinnewyearhelper.shared.generated.resources.templates_delete
import linkedinnewyearhelper.shared.generated.resources.templates_delete_text
import linkedinnewyearhelper.shared.generated.resources.templates_delete_title
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun TemplateDeleteAlertDialog(
    templateName: String,
    onDelete: () -> Unit,
    onCancelDelete: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onCancelDelete,
        title = { Text(stringResource(Res.string.templates_delete_title, templateName)) },
        text = { Text(stringResource(Res.string.templates_delete_text)) },
        confirmButton = { TextButton(onClick = onDelete) { Text(stringResource(Res.string.templates_delete)) } },
        dismissButton = { TextButton(onClick = onCancelDelete) { Text(stringResource(Res.string.templates_cancel)) } },
    )
}

@Preview
@Composable
private fun PreviewTemplateDeleteAlertDialog() = MaterialThemeOnGray {
    TemplateDeleteAlertDialog("New year", {}, {})
}
