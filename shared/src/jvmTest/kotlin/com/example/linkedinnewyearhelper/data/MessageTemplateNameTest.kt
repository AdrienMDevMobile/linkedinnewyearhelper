package com.example.linkedinnewyearhelper.data

import com.example.linkedinnewyearhelper.data.models.MessageTemplate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MessageTemplateNameTest {
    @Test
    fun `Message Template names must be valid, unique ignoring case, and at most ten`() {
        val one = listOf(MessageTemplate("My clients_2027-x", emptyMap()))
        assertEquals(NameError.Required, nameError("", emptyList()))
        assertEquals(NameError.InvalidChars, nameError("Clients/2027", emptyList()))
        assertEquals(NameError.InvalidChars, nameError("Clients é", emptyList()))
        assertEquals(NameError.TooLong(30), nameError("x".repeat(31), emptyList()))
        assertNull(nameError("x".repeat(30), emptyList()))
        assertNull(nameError("My clients_2027-x", emptyList()))
        assertEquals(NameError.Duplicate("MY CLIENTS_2027-X"), nameError("MY CLIENTS_2027-X", one))

        val ten = (1..10).map { MessageTemplate("T$it", emptyMap()) }
        assertEquals(NameError.TooMany(10), nameError("Eleventh", ten))
        assertNull(nameError("Renamed", ten, renaming = "T2"))
    }
}
