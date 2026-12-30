package com.example.linkedinnewyearhelper.data

import com.example.linkedinnewyearhelper.data.models.Connection
import java.time.Duration
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals

class PendingAndMessagedTest {
    private val now = Instant.parse("2027-01-01T10:00:00Z")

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
