package com.example.linkedinnewyearhelper.view.view.connections

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.LinearProgressIndicator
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
import com.example.linkedinnewyearhelper.view.viewmodel.COUNTDOWN_MILLIS
import linkedinnewyearhelper.shared.generated.resources.Res
import linkedinnewyearhelper.shared.generated.resources.cancel
import linkedinnewyearhelper.shared.generated.resources.countdown_validate
import org.jetbrains.compose.resources.stringResource
import java.time.Duration
import java.time.Instant

@Composable
internal fun Countdown(
    started: Instant,
    onCancel: () -> Unit,
    onValidate: () -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        // from the ViewModel's start time, so scrolling the row away and back doesn't restart the bar
        var progress by remember { mutableStateOf(0f) }
        LaunchedEffect(started) {
            while (true) withFrameMillis {
                progress = Duration.between(started, Instant.now())
                    .toMillis() / COUNTDOWN_MILLIS.toFloat()
            }
        }
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier.weight(1f)
        )
        TextButton(onClick = onCancel) { Text(stringResource(Res.string.cancel)) }
        TextButton(onClick = onValidate) { Text(stringResource(Res.string.countdown_validate)) }
    }
}
