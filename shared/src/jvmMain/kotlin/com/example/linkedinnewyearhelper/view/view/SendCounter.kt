package com.example.linkedinnewyearhelper.view.view

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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

private fun PreviewSendCounterZero(){}
private fun PreviewSendCounterOne(){}
private fun PreviewSendCounterMany(){}
