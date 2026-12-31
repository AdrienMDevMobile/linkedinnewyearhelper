package com.example.linkedinnewyearhelper.view.view.global

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.linkedinnewyearhelper.view.view.APP_NAME
import com.example.linkedinnewyearhelper.view.view.connections.SendCounter
import com.example.linkedinnewyearhelper.view.view.shared.AppIcons
import com.example.linkedinnewyearhelper.view.view.shared.MaterialThemeOnGray
import com.example.linkedinnewyearhelper.view.viewmodel.Tab
import linkedinnewyearhelper.shared.generated.resources.Res
import linkedinnewyearhelper.shared.generated.resources.open_data_folder
import org.jetbrains.compose.resources.stringResource

@Composable
fun Sidebar(tab: Tab, onSelect: (Tab) -> Unit, onOpenDataFolder: () -> Unit, counter: @Composable () -> Unit) {
    Column(
        Modifier.width(220.dp).fillMaxHeight().background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(horizontal = 12.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(APP_NAME, Modifier.padding(start = 16.dp, top = 4.dp, bottom = 16.dp), style = MaterialTheme.typography.titleMedium)
        NAV.forEach { [t, label, icon] ->
            NavigationDrawerItem(
                label = { Text(stringResource(label)) },
                icon = { Icon(icon, contentDescription = null) },
                selected = tab == t,
                onClick = { onSelect(t) },
            )
        }
        Spacer(Modifier.weight(1f))
        counter()
        TextButton(onClick = onOpenDataFolder) {
            Icon(AppIcons.Folder, contentDescription = null, Modifier.size(18.dp))
            Text(
                stringResource(Res.string.open_data_folder),
                Modifier.padding(start = 8.dp).weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Preview
@Composable
private fun PreviewSidebar() = MaterialThemeOnGray {
    Box(Modifier.heightIn(max = 600.dp)) {
        Sidebar(Tab.CONNECTIONS, {}, {}) {
            SendCounter(
                4,
                12,
                Modifier.fillMaxWidth(),
                floating = false
            )
        }
    }
}