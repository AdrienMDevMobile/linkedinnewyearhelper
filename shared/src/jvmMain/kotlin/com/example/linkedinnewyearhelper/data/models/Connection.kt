package com.example.linkedinnewyearhelper.data.models

import java.time.Instant

data class Connection(
    val id: Int,
    val firstName: String,
    val lastName: String,
    val url: String,
    val company: String,
    val messagedAt: Instant?,
    val position: String = "",
)
