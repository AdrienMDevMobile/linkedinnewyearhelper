@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.linkedinnewyearhelper.view.view.connections

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.linkedinnewyearhelper.view.view.shared.MaterialThemeOnGray
import linkedinnewyearhelper.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SortToggle(alphabetical: Boolean, onSortAlphabetically: (Boolean) -> Unit) =
    SingleChoiceSegmentedButtonRow {
        listOf(
            Res.string.sort_alphabetical to true,
            Res.string.sort_export_order to false
        ).forEachIndexed { i, [label, value] ->
            SegmentedButton(
                alphabetical == value,
                { onSortAlphabetically(value) },
                SegmentedButtonDefaults.itemShape(i, 2)
            ) { Text(stringResource(label)) }
        }
    }

@Preview
@Composable
private fun PreviewSortToggleAlphabetical() = MaterialThemeOnGray { SortToggle(true) {} }

@Preview
@Composable
private fun PreviewSortToggleExportOrder() = MaterialThemeOnGray { SortToggle(false) {} }
