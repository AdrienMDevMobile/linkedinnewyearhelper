package com.example.linkedinnewyearhelper.data

import java.awt.Toolkit
import java.awt.datatransfer.StringSelection

interface Clipboard {
    fun put(text: String)
}

object SystemClipboard : Clipboard {
    override fun put(text: String) = Toolkit.getDefaultToolkit().systemClipboard.setContents(StringSelection(text), null)
}
