package com.example.linkedinnewyearhelper.data

import com.example.linkedinnewyearhelper.data.models.Connection
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ConnectionsExportTest {
    @Test
    fun `parsing an export skips note lines and keeps quoted commas and accents`() {
        assertEquals(
            listOf(
                Connection(0, "Hélène", "Martin", "https://www.linkedin.com/in/helene", "Acme, Inc", null),
                Connection(1, "Bob", "Zoë", "https://www.linkedin.com/in/bob", "", null),
            ),
            parseExport("Connections.csv", EXPORT),
        )
    }

    @Test
    fun `parsing drops Connections with no first and no last name`() {
        val parsed = parseExport("c.csv", "First Name,Last Name,URL\n,,u0\n  ,  ,u1\nAnn,,u2\n,Lee,u3\n")

        assertEquals(listOf(0 to "u2", 1 to "u3"), parsed.map { it.id to it.url })
    }

    @Test
    fun `a file that is not a Connections Export says which columns are missing`() {
        val e = assertFailsWith<IllegalArgumentException> { parseExport("c.csv", "Name,Email\nAlice,a@x.com\n") }

        assertEquals("c.csv is not a Connections Export: missing First Name, Last Name, URL", e.message)
    }
}
