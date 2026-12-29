package com.example.linkedinnewyearhelper.data

import java.time.Duration
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class RulesTest {
    private val now = Instant.parse("2027-01-01T10:00:00Z")
    private fun person(id: Int, first: String, last: String = "X", company: String = "", at: Instant? = null) =
        Connection(id, first, last, "u$id", company, at)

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

    @Test
    fun `the Message fills known placeholders and leaves unknown ones`() {
        val helene = person(0, "Hélène", "Martin", "Acme, Inc")
        val text = "Happy New Year {firstName} {lastName} at {company}! {fristName}"

        assertEquals("Happy New Year Hélène Martin at Acme, Inc! {fristName}", fillMessage(text, helene))
        assertEquals(setOf("{fristName}"), unknownPlaceholders(text))
    }

    @Test
    fun `copy is blocked when the Language Version is missing or uses an empty field`() {
        val bob = person(1, "Bob") // no company
        val template = MessageTemplate("Clients", mapOf(Language.EN to "Hi {firstName} from {company}", Language.FR to "Salut {firstName}"))

        assertEquals("Missing company", copyBlockedReason(bob, template, Language.EN))
        assertNull(copyBlockedReason(bob, template, Language.FR))
        assertEquals("No EN version", copyBlockedReason(bob, MessageTemplate("Clients", mapOf(Language.FR to "Salut")), Language.EN))
    }

    @Test
    fun `Message Template names must be valid, unique ignoring case, and at most ten`() {
        val one = listOf(MessageTemplate("My clients_2027-x", emptyMap()))
        assertEquals("Name is required", nameError("", emptyList()))
        assertEquals("Use only letters, digits, spaces, - and _", nameError("Clients/2027", emptyList()))
        assertEquals("Name is longer than 30 characters", nameError("x".repeat(31), emptyList()))
        assertNull(nameError("My clients_2027-x", emptyList()))
        assertEquals("A Message Template named MY CLIENTS_2027-X already exists", nameError("MY CLIENTS_2027-X", one))

        val ten = (1..10).map { MessageTemplate("T$it", emptyMap()) }
        assertEquals("You can have at most 10 Message Templates", nameError("Eleventh", ten))
        assertNull(nameError("Renamed", ten, renaming = "T2"))
    }

    @Test
    fun `Pending is alphabetical by first then last name with accents, or in Export order, and Messaged is newest first`() {
        val list = listOf(
            person(0, "Zoé", at = now.plusSeconds(60)),
            person(1, "Émile"),
            person(2, "emma", at = now),
            person(3, "Eric"),
            person(4, "Anna"),
        )
        fun names(l: List<Connection>) = l.map { it.firstName }

        assertEquals(listOf("Anna", "Émile", "Eric"), names(pending(list, alphabetical = true)))
        assertEquals(listOf("Émile", "Eric", "Anna"), names(pending(list, alphabetical = false)))
        assertEquals(listOf("Zoé", "emma"), names(messaged(list)))
        assertEquals(listOf("Anna", "Émile", "emma", "Eric", "Zoé"), names(pending(list.map { it.copy(messagedAt = null) }, alphabetical = true)))
    }

    @Test
    fun `the send counter counts Messaged marks in the last 24 hours and 7 days`() {
        val list = listOf(8 * 24L, 6 * 24L, 25L, 23L).mapIndexed { i, hoursAgo -> person(i, "P$i", at = now.minus(Duration.ofHours(hoursAgo))) }

        assertEquals(1, messagedWithin(list, Duration.ofHours(24), now))
        assertEquals(3, messagedWithin(list, Duration.ofDays(7), now))
        // the 23h-old mark slides out of the day
        assertEquals(0, messagedWithin(list, Duration.ofHours(24), now.plus(Duration.ofHours(2))))
    }
}
