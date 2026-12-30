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
import linkedinnewyearhelper.shared.generated.resources.Res
import linkedinnewyearhelper.shared.generated.resources.send_counter
import linkedinnewyearhelper.shared.generated.resources.send_counter_hint
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SendCounter(day: Int, week: Int, modifier: Modifier) {
    Surface(
        modifier,
        shape = MaterialTheme.shapes.medium,
        tonalElevation = 3.dp,
        shadowElevation = 3.dp
    ) {
        Hint(stringResource(Res.string.send_counter_hint)) {
            Text(
                stringResource(Res.string.send_counter, day, week),
                Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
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
