@file:OptIn(ExperimentalFoundationApi::class)

package com.example.linkedinnewyearhelper.view.view

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.TooltipArea
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/** Shows [text] on hover, or just [content] when [text] is null. Shared by the screens. */
@Composable
internal fun Hint(text: String?, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    if (text == null) return Box(modifier) { content() }
    TooltipArea(
        tooltip = { Surface(color = MaterialTheme.colorScheme.inverseSurface, shape = MaterialTheme.shapes.small) { Text(text, Modifier.padding(6.dp), color = MaterialTheme.colorScheme.inverseOnSurface) } },
        modifier = modifier,
    ) { content() }
}

// the tooltip only shows on hover: use the interactive preview mode to see it
@Preview
@Composable
private fun MaterialHintOnGray() {
    MaterialThemeOnGray { Hint("Shown on hover") { Text("Hover me", Modifier.padding(8.dp)) } }
}