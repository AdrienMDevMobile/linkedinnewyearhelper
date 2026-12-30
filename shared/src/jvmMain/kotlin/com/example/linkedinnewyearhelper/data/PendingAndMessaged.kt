package com.example.linkedinnewyearhelper.data

import com.example.linkedinnewyearhelper.data.models.Connection
import java.text.Collator
import java.time.Duration
import java.time.Instant

/** Pending Connections, alphabetical (first then last name, accent-aware) or in Export order. */
fun pending(connections: List<Connection>, alphabetical: Boolean): List<Connection> {
    val list = connections.filter { it.messagedAt == null }
    if (!alphabetical) return list
    val collator = Collator.getInstance()
    return list.sortedWith(compareBy(collator) { c: Connection -> c.firstName }.thenBy(collator) { it.lastName })
}

/** Messaged Connections, newest mark first. */
fun messaged(connections: List<Connection>): List<Connection> =
    connections.filter { it.messagedAt != null }.sortedByDescending { it.messagedAt }

/** How many Connections were marked Messaged in the last [window]. Reset or unticking lowers it: accepted. */
fun messagedWithin(connections: List<Connection>, window: Duration, now: Instant): Int {
    val since = now - window
    return connections.count { it.messagedAt?.isAfter(since) == true }
}
