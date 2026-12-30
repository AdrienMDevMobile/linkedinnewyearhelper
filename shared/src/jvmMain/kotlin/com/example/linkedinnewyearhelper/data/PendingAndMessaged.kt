package com.example.linkedinnewyearhelper.data

import com.example.linkedinnewyearhelper.data.models.Connection
import java.text.Collator
import java.time.Duration
import java.time.Instant

fun pending(connections: List<Connection>, alphabetical: Boolean): List<Connection> {
    val list = connections.filter { it.messagedAt == null }
    if (!alphabetical) return list
    val collator = Collator.getInstance()
    return list.sortedWith(compareBy(collator) { c: Connection -> c.firstName }.thenBy(collator) { it.lastName })
}

fun messaged(connections: List<Connection>): List<Connection> =
    connections.filter { it.messagedAt != null }.sortedByDescending { it.messagedAt }

fun messagedWithin(connections: List<Connection>, window: Duration, now: Instant): Int {
    val since = now - window
    return connections.count { it.messagedAt?.isAfter(since) == true }
}
