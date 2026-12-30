package com.example.linkedinnewyearhelper.view

import java.awt.FileDialog
import java.awt.Frame
import java.io.File

internal fun pickExport(window: Frame): File? {
    val dialog = FileDialog(window, "Choose Connections.csv", FileDialog.LOAD).apply { isVisible = true }
    return dialog.file?.let { File(dialog.directory, it) }
}
