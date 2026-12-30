package com.example.linkedinnewyearhelper.view.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.linkedinnewyearhelper.data.models.Connection
import com.example.linkedinnewyearhelper.data.models.Language
import com.example.linkedinnewyearhelper.data.models.MessageTemplate
import java.time.Instant

/** Sample data shared by the @Preview functions of this package. */
internal val previewConnections = listOf(
    Connection(1, "Ada", "Lovelace", "https://www.linkedin.com/in/ada", "Analytical Engines", null),
    Connection(2, "Alan", "Turing", "https://www.linkedin.com/in/alan", "Bletchley Park", null),
    Connection(3, "Grace", "Hopper", "", "", null),
)

internal val previewMessaged = previewConnections.map { it.copy(messagedAt = Instant.parse("2026-12-28T10:15:00Z")) }

internal val previewTemplates = listOf(
    MessageTemplate("New year", mapOf(Language.EN to "Happy new year {firstName}!", Language.FR to "Bonne année {firstName} !")),
    MessageTemplate("Colleagues", mapOf(Language.EN to "Happy new year to everyone at {company}!")),
    MessageTemplate("Short", mapOf(Language.FR to "Bonne année !")),
)

internal val noBlock: (Connection, MessageTemplate, Language) -> String? = { _, _, _ -> null }

@Composable
internal fun MaterialThemeOnGray(content: @Composable () -> Unit) = MaterialTheme {
    Box(Modifier.background(Color.LightGray).padding(8.dp)) { content() }
}
