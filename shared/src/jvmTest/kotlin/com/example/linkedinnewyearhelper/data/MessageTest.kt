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

        assertEquals("Missing company", copyBlockedReason(bob, template, Language.EN))
        assertNull(copyBlockedReason(bob, template, Language.FR))
        assertEquals("No EN version", copyBlockedReason(bob, MessageTemplate("Clients", mapOf(Language.FR to "Salut")), Language.EN))
    }
}
