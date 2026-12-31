package com.example.linkedinnewyearhelper.view.view.connections

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.example.linkedinnewyearhelper.data.models.Connection
import com.example.linkedinnewyearhelper.view.theme.focusRing
import com.example.linkedinnewyearhelper.view.view.shared.Hint
import com.example.linkedinnewyearhelper.view.view.shared.MaterialThemeOnGray
import com.example.linkedinnewyearhelper.view.view.shared.previewConnections
import linkedinnewyearhelper.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ConnectionInfosUi(connection: Connection, focused: Boolean, onOpenProfile: () -> Unit) {
    if (focused) ConnectionInfosUiFocused(connection, onOpenProfile)
    else ConnectionInfosUiUnfocused(connection, onOpenProfile)
}

@Composable
internal fun ConnectionInfosUiFocused(connection: Connection, onOpenProfile: () -> Unit) {
    Name(connection, MaterialTheme.typography.titleMedium, onOpenProfile)
    Text(
        listOf(connection.position, connection.company).filter { it.isNotBlank() }.joinToString(" · "),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSecondaryContainer,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
internal fun ConnectionInfosUiUnfocused(connection: Connection, onOpenProfile: () -> Unit) {
    Row {
        Name(connection, MaterialTheme.typography.bodyMedium, onOpenProfile)
        if (connection.company.isNotBlank() && hasName(connection)) Text(
            " · ${connection.company}",
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun Name(connection: Connection, style: TextStyle, onOpenProfile: () -> Unit) {
    val noName = stringResource(Res.string.connection_no_name)
    val name = "${connection.firstName} ${connection.lastName}".trim().ifEmpty { connection.company.ifBlank { noName } }
    if (connection.url.isBlank()) Hint(stringResource(Res.string.connection_no_url)) {
        Text(name, style = style, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
    else Text(
        name,
        Modifier.focusRing(MaterialTheme.shapes.extraSmall).pointerHoverIcon(PointerIcon.Hand).clickable(onClick = onOpenProfile),
        style = style,
        color = MaterialTheme.colorScheme.primary,
        textDecoration = TextDecoration.Underline,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

private fun hasName(c: Connection) = "${c.firstName}${c.lastName}".isNotBlank()

@Preview
@Composable
private fun PreviewConnectionInfosUiFocused() = MaterialThemeOnGray {
    Column { ConnectionInfosUiFocused(previewConnections[0]) {} }
}

@Preview
@Composable
private fun PreviewConnectionInfosUiUnfocused() = MaterialThemeOnGray {
    ConnectionInfosUiUnfocused(previewConnections[0]) {}
}
