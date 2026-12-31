package com.example.linkedinnewyearhelper.data

import com.example.linkedinnewyearhelper.data.models.Language
import com.example.linkedinnewyearhelper.data.models.MessageTemplate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MessageTest {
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

        assertEquals(CopyBlocked.Missing(listOf("{company}")), copyBlockedReason(bob, template, Language.EN))
        assertNull(copyBlockedReason(bob, template, Language.FR))
        assertEquals(CopyBlocked.NoVersion(Language.EN), copyBlockedReason(bob, MessageTemplate("Clients", mapOf(Language.FR to "Salut")), Language.EN))
    }

    @Test
    fun `missing fields are listed in placeholder order, whatever their order in the text`() {
        val nameless = person(2, " ", " ", "Acme")
        val template = MessageTemplate("Clients", mapOf(Language.EN to "{lastName}, {firstName} at {company}"))

        assertEquals(CopyBlocked.Missing(listOf("{firstName}", "{lastName}")), copyBlockedReason(nameless, template, Language.EN))
    }
}
