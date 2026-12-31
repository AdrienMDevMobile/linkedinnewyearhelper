package com.example.linkedinnewyearhelper.view.view.connections

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.linkedinnewyearhelper.view.view.shared.MaterialThemeOnGray
import linkedinnewyearhelper.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

private val DATE = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM)

@Composable
internal fun ConnectionMessagedAtText(messagedAt: Instant) = Text(
    stringResource(Res.string.messaged_at, DATE.format(messagedAt.atZone(ZoneId.systemDefault()))),
    style = MaterialTheme.typography.bodySmall,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
)

@Preview
@Composable
private fun PreviewConnectionMessagedAtText() =
    MaterialThemeOnGray { ConnectionMessagedAtText(Instant.parse("2026-01-01T10:15:00Z")) }
