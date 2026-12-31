package com.example.linkedinnewyearhelper.view.view.global

import androidx.compose.foundation.background
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.linkedinnewyearhelper.view.view.APP_NAME
import com.example.linkedinnewyearhelper.view.view.shared.AppIcons
import com.example.linkedinnewyearhelper.view.view.shared.MaterialThemeOnGray
import com.example.linkedinnewyearhelper.view.viewmodel.Tab
import linkedinnewyearhelper.shared.generated.resources.Res
import linkedinnewyearhelper.shared.generated.resources.open_data_folder
import org.jetbrains.compose.resources.stringResource

/** Width of the collapsed [Sidebar] (the M3 NavigationRail width): reserve it next to the content. */
val SIDEBAR_COLLAPSED = 80.dp

/** Icons only ([Rail]); on hover, expands over the content to show the names. */
@Composable
fun Sidebar(tab: Tab, onSelect: (Tab) -> Unit, onOpenDataFolder: () -> Unit) {
    val hover = remember { MutableInteractionSource() }
    val expanded by hover.collectIsHoveredAsState()
    // hoverable sits on the stable Box, so swapping rail/drawer underneath does not fire a hover exit
    Box(Modifier.fillMaxHeight().hoverable(hover)) {
        if (!expanded) Rail(tab, onSelect, onOpenDataFolder)
        else Column(
            Modifier.width(220.dp).fillMaxHeight().shadow(3.dp)
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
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
}

@Preview
@Composable
private fun PreviewSidebar() = MaterialThemeOnGray {
    Box(Modifier.heightIn(max = 600.dp)) { Sidebar(Tab.CONNECTIONS, {}, {}) }
}
