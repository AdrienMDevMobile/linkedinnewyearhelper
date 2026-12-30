package com.example.linkedinnewyearhelper.data

import com.example.linkedinnewyearhelper.data.models.MessageTemplate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MessageTemplateNameTest {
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
}
