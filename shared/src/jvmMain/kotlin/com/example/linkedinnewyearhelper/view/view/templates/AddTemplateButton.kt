package com.example.linkedinnewyearhelper.view.view.templates

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.linkedinnewyearhelper.view.theme.focusRing
import com.example.linkedinnewyearhelper.view.view.shared.MaterialThemeOnGray
import linkedinnewyearhelper.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun AddTemplateButton(canAdd: Boolean, onAdd: () -> Unit) {
    FilledTonalButton(onClick = onAdd, Modifier.fillMaxWidth().padding(top = 8.dp).focusRing(), enabled = canAdd) {
        Text(stringResource(Res.string.templates_add))
    }
}

@Preview
@Composable
private fun PreviewAddTemplateButton() = MaterialThemeOnGray {
    // the width it gets inside TemplateList
    Box(Modifier.width(232.dp)) { AddTemplateButton(canAdd = true) {} }
}

@Preview
@Composable
private fun PreviewAddTemplateButtonDisabled() = MaterialThemeOnGray {
    Box(Modifier.width(232.dp)) { AddTemplateButton(canAdd = false) {} }
}
