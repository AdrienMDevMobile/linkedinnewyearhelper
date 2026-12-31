package com.example.linkedinnewyearhelper.view.view.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.linkedinnewyearhelper.data.models.Connection
import com.example.linkedinnewyearhelper.data.models.Language
import com.example.linkedinnewyearhelper.data.models.MessageTemplate
import com.example.linkedinnewyearhelper.view.theme.AppTheme
import java.time.Instant

internal val previewConnections = listOf(
    Connection(1, "Ada", "Lovelace", "https://www.linkedin.com/in/ada", "Analytical Engines", position = "Programmer", messagedAt = null),
    Connection(2, "Alan", "Turing", "https://www.linkedin.com/in/alan", "Bletchley Park", position = "Cryptanalyst", messagedAt = null),
    Connection(3, "Grace", "Hopper", "", "", messagedAt = null),
)

internal val previewMessaged = previewConnections.map { it.copy(messagedAt = Instant.parse("2026-12-28T10:15:00Z")) }

internal val previewTemplates = listOf(
    MessageTemplate("New year", mapOf(Language.EN to "Happy new year {firstName}!", Language.FR to "Bonne année {firstName} !")),
    MessageTemplate("Colleagues", mapOf(Language.EN to "Happy new year to everyone at {company}!")),
    MessageTemplate("Short", mapOf(Language.FR to "Bonne année !")),
)

internal val previewTemplateNames = previewTemplates.map { it.name }

@Composable
internal fun MaterialThemeOnGray(content: @Composable () -> Unit) = AppTheme(dark = false) {
    Box(Modifier.background(MaterialTheme.colorScheme.surface).padding(8.dp)) { content() }
}
