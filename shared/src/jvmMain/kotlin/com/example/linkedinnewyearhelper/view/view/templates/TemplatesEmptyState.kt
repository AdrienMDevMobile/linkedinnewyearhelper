package com.example.linkedinnewyearhelper.view.view.templates

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.linkedinnewyearhelper.view.view.shared.MaterialThemeOnGray
import linkedinnewyearhelper.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun TemplatesEmptyState(modifier: Modifier = Modifier) {
    Column(modifier, Arrangement.Center, Alignment.CenterHorizontally) {
        Text(stringResource(Res.string.templates_empty_title), style = MaterialTheme.typography.titleLarge)
        Text(
            stringResource(Res.string.templates_empty_text),
            Modifier.padding(top = 8.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview
@Composable
private fun PreviewTemplatesEmptyState() = MaterialThemeOnGray { TemplatesEmptyState() }
