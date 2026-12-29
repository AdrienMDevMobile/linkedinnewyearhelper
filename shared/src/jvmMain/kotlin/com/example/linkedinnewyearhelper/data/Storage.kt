package com.example.linkedinnewyearhelper.data

import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption

/** Via a temp file, so a crash mid-write never leaves a half-written [file]. */
internal fun writeAtomically(file: File, text: String) {
    file.parentFile.mkdirs()
    val tmp = File(file.parentFile, file.name + ".tmp")
    tmp.writeText(text)
    Files.move(tmp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
}
