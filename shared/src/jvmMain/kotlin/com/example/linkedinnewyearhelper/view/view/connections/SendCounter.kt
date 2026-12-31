package com.example.linkedinnewyearhelper.view.view.connections

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.linkedinnewyearhelper.view.view.shared.Hint
import com.example.linkedinnewyearhelper.view.view.shared.MaterialThemeOnGray
import linkedinnewyearhelper.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource

/** A floating pill over the table, or a flat card in the expanded sidebar. */
@Composable
internal fun SendCounter(day: Int, week: Int, modifier: Modifier, floating: Boolean = true) {
    Surface(
        modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shadowElevation = if (floating) 3.dp else 0.dp,
    ) {
        Hint(stringResource(Res.string.send_counter_hint)) {
            Text(
                stringResource(Res.string.send_counter, day, week),
                Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Preview
@Composable
private fun MaterialSendCounterZeroOnGray() {
    MaterialThemeOnGray { SendCounter(0, 0, Modifier) }
}

@Preview
@Composable
private fun MaterialSendCounterOneOnGray() {
    MaterialThemeOnGray { SendCounter(1, 1, Modifier) }
}

@Preview
@Composable
private fun MaterialSendCounterManyOnGray() {
    MaterialThemeOnGray { SendCounter(42, 180, Modifier) }
}

@Preview
@Composable
private fun MaterialSendCounterCardOnGray() {
    MaterialThemeOnGray { SendCounter(4, 12, Modifier, floating = false) }
}
