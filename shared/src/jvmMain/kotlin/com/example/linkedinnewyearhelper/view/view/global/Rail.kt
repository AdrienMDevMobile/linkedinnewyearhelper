package com.example.linkedinnewyearhelper.view.view.global

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.linkedinnewyearhelper.view.view.shared.AppIcons
import com.example.linkedinnewyearhelper.view.view.shared.Hint
import com.example.linkedinnewyearhelper.view.view.shared.MaterialThemeOnGray
import com.example.linkedinnewyearhelper.view.viewmodel.Tab
import linkedinnewyearhelper.shared.generated.resources.Res
import linkedinnewyearhelper.shared.generated.resources.open_data_folder
import org.jetbrains.compose.resources.stringResource

@Composable
fun Rail(tab: Tab, onSelect: (Tab) -> Unit, onOpenDataFolder: () -> Unit) {
    NavigationRail(
        Modifier.fillMaxHeight(),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        NAV.forEach { [t, label, icon] ->
            NavigationRailItem(
                selected = tab == t,
                onClick = { onSelect(t) },
                icon = { Icon(icon, contentDescription = null) },
                label = { Text(stringResource(label)) },
            )
        }
        Spacer(Modifier.weight(1f))
        val folder = stringResource(Res.string.open_data_folder)
        Hint(folder) {
            IconButton(onClick = onOpenDataFolder) {
                Icon(
                    AppIcons.Folder,
                    contentDescription = folder
                )
            }
        }
    }
}

@Preview
@Composable
private fun PreviewRail() =
    MaterialThemeOnGray { Box(Modifier.heightIn(max = 600.dp)) { Rail(Tab.TEMPLATES, {}, {}) } }