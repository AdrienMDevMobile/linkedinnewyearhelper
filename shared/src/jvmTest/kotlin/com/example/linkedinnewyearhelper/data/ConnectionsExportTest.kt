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
                Connection(0, "Hélène", "Martin", "https://www.linkedin.com/in/helene", "Acme, Inc", position = "CTO, Founder", messagedAt = null),
                Connection(1, "Bob", "Zoë", "https://www.linkedin.com/in/bob", "", position = "Dev", messagedAt = null),
            ),
            parseExport("Connections.csv", EXPORT),
        )
    }

    @Test
    fun `an export without a Position column gives an empty position`() {
        val parsed = parseExport("c.csv", "First Name,Last Name,URL,Company\nAnn,Lee,u0,Acme\n")

        assertEquals(listOf("Ann" to ""), parsed.map { it.firstName to it.position })
    }

    @Test
    fun `parsing drops Connections with no first and no last name`() {
        val parsed = parseExport("c.csv", "First Name,Last Name,URL\n,,u0\n  ,  ,u1\nAnn,,u2\n,Lee,u3\n")

        assertEquals(listOf(0 to "u2", 1 to "u3"), parsed.map { it.id to it.url })
    }

    @Test
    fun `a file that is not a Connections Export says which columns are missing`() {
        val e = assertFailsWith<NotAConnectionsExport> { parseExport("c.csv", "Name,Email,url\nAlice,a@x.com,u\n") }

        // header names are matched exactly: "url" is not "URL"
        assertEquals("c.csv" to listOf("First Name", "Last Name", "URL"), e.fileName to e.missing)
    }
}
