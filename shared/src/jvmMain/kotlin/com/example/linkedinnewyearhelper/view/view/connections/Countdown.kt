package com.example.linkedinnewyearhelper.view.view.connections

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.linkedinnewyearhelper.view.theme.focusRing
import com.example.linkedinnewyearhelper.view.view.shared.MaterialThemeOnGray
import com.example.linkedinnewyearhelper.view.viewmodel.COUNTDOWN_MILLIS
import linkedinnewyearhelper.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import java.time.Duration
import java.time.Instant
import kotlin.math.ceil

/** Takes the place of a row's template cells: bar, seconds left, Cancel, Validate now. [compact] fits a 40 dp row. */
@Composable
internal fun Countdown(
    started: Instant,
    compact: Boolean,
    onCancel: () -> Unit,
    onValidate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // from the ViewModel's start time, so scrolling the row away and back doesn't restart the bar
    var progress by remember { mutableStateOf(0f) }
    LaunchedEffect(started) {
        while (true) withFrameMillis {
            progress = (Duration.between(started, Instant.now()).toMillis() / COUNTDOWN_MILLIS.toFloat()).coerceIn(0f, 1f)
        }
    }
    val seconds = ceil((1 - progress) * COUNTDOWN_MILLIS / 1000).toInt().coerceAtLeast(1)
    Row(modifier.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.weight(1f).height(4.dp),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.outlineVariant,
            strokeCap = StrokeCap.Round,
            gapSize = 0.dp,
            drawStopIndicator = {},
        )
        Text(
            stringResource(Res.string.countdown_seconds, seconds),
            Modifier.padding(horizontal = 8.dp),
            style = if (compact) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyMedium,
            maxLines = 1,
        )
        val buttonModifier = Modifier.focusRing().then(if (compact) Modifier.height(32.dp) else Modifier)
        val padding = PaddingValues(horizontal = if (compact) 8.dp else 12.dp)
        TextButton(onClick = onCancel, buttonModifier, contentPadding = padding) { Text(stringResource(Res.string.cancel), maxLines = 1) }
        TextButton(onClick = onValidate, buttonModifier, contentPadding = padding) {
            Text(stringResource(Res.string.countdown_validate), maxLines = 1)
        }
    }
}

@Preview
@Composable
private fun PreviewCountdown() = MaterialThemeOnGray { Countdown(Instant.now(), compact = false, {}, {}) }

@Preview
@Composable
private fun PreviewCountdownCompact() = MaterialThemeOnGray { Countdown(Instant.now(), compact = true, {}, {}) }
