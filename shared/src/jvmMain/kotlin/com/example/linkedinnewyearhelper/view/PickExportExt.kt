package com.example.linkedinnewyearhelper.view

import java.awt.FileDialog
import java.awt.Frame
import java.io.File

/** Opens the native file picker over [window]; returns the chosen Connections Export, or null if cancelled. */
internal fun pickExport(window: Frame): File? {
    val dialog = FileDialog(window, "Choose Connections.csv", FileDialog.LOAD).apply { isVisible = true }
    return dialog.file?.let { File(dialog.directory, it) }
}
