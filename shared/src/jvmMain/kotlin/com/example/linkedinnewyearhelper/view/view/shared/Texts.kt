package com.example.linkedinnewyearhelper.view.view.shared

import androidx.compose.runtime.Composable
import com.example.linkedinnewyearhelper.data.CopyBlocked
import com.example.linkedinnewyearhelper.data.NameError
import com.example.linkedinnewyearhelper.view.viewmodel.Notice
import linkedinnewyearhelper.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource

// the data layer and ViewModels return codes; these turn them into EN or FR text

@Composable
internal fun CopyBlocked.text(): String = when (this) {
    is CopyBlocked.NoVersion -> stringResource(Res.string.copy_blocked_no_version, language.name)
    is CopyBlocked.Missing -> stringResource(Res.string.copy_blocked_missing, placeholders.map { placeholderLabel(it) }.joinToString())
}

@Composable
private fun placeholderLabel(token: String): String = when (token) {
    "{firstName}" -> stringResource(Res.string.placeholder_first_name)
    "{lastName}" -> stringResource(Res.string.placeholder_last_name)
    "{company}" -> stringResource(Res.string.placeholder_company)
    else -> token
}

@Composable
internal fun NameError.text(): String = when (this) {
    NameError.Required -> stringResource(Res.string.name_required)
    is NameError.TooLong -> stringResource(Res.string.name_too_long, max)
    NameError.InvalidChars -> stringResource(Res.string.name_invalid_chars)
    is NameError.Duplicate -> stringResource(Res.string.name_duplicate, name)
    is NameError.TooMany -> stringResource(Res.string.templates_max, max)
}

@Composable
internal fun Notice.text(): String = when (this) {
    is Notice.Imported -> stringResource(Res.string.notice_imported, count, fileName)
    Notice.AllPending -> stringResource(Res.string.notice_all_pending)
    is Notice.NotAnExport -> stringResource(Res.string.notice_not_export, fileName, missing.joinToString())
    is Notice.Error -> text
}
