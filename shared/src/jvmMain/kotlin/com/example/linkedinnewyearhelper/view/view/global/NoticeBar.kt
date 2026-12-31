package com.example.linkedinnewyearhelper.view.view.global

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.linkedinnewyearhelper.view.view.shared.AppIcons
import com.example.linkedinnewyearhelper.view.view.shared.MaterialThemeOnGray
import com.example.linkedinnewyearhelper.view.view.shared.text
import com.example.linkedinnewyearhelper.view.viewmodel.Notice
import linkedinnewyearhelper.shared.generated.resources.Res
import linkedinnewyearhelper.shared.generated.resources.dismiss
import org.jetbrains.compose.resources.stringResource

@Composable
fun NoticeBar(notice: Notice, onDismiss: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        Modifier.padding(top = 12.dp).fillMaxWidth()
            .semantics { liveRegion = if (notice.isError) LiveRegionMode.Assertive else LiveRegionMode.Polite },
        shape = MaterialTheme.shapes.medium,
        color = if (notice.isError) colors.errorContainer else colors.secondaryContainer,
        contentColor = if (notice.isError) colors.onErrorContainer else colors.onSecondaryContainer,
    ) {
        Row(
            Modifier.heightIn(min = 48.dp).padding(start = 16.dp, end = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(if (notice.isError) AppIcons.Error else AppIcons.Info, contentDescription = null)
            Text(notice.text(), Modifier.weight(1f).padding(vertical = 8.dp), style = MaterialTheme.typography.bodyMedium)
            TextButton(onClick = onDismiss, colors = ButtonDefaults.textButtonColors(contentColor = LocalContentColor.current)) {
                Text(stringResource(Res.string.dismiss))
            }
        }
    }
}

@Preview
@Composable
private fun PreviewNoticeInfo() = MaterialThemeOnGray { NoticeBar(Notice.Imported(212, "Connections.csv")) {} }

@Preview
@Composable
private fun PreviewNoticeError() = MaterialThemeOnGray { NoticeBar(Notice.NotAnExport("c.csv", listOf("First Name", "URL"))) {} }
