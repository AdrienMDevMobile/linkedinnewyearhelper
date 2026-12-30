package com.example.linkedinnewyearhelper.data

import com.example.linkedinnewyearhelper.data.models.Connection
import java.io.File
import java.time.Instant

fun person(id: Int, first: String, last: String = "X", company: String = "", at: Instant? = null) =
    Connection(id, first, last, "u$id", company, at)

val EXPORT = """
Notes:
"When exporting your connection data, you may notice that some of the email addresses are missing."

First Name,Last Name,URL,Email Address,Company,Position,Connected On
Hélène,Martin,https://www.linkedin.com/in/helene,,"Acme, Inc","CTO, Founder",01 Jan 2024
Bob,Zoë,https://www.linkedin.com/in/bob,bob@x.com,,Dev,02 Jan 2024
""".trimStart()

/** A Connections Export file next to (not inside) the data folder [dataDir]. */
fun exportFile(dataDir: File, text: String = EXPORT) =
    File(dataDir.parentFile, "Connections-${System.nanoTime()}.csv").apply { writeText(text) }

class FakeClipboard : Clipboard {
    var text: String? = null
    override fun put(text: String) { this.text = text }
}
