package com.example.linkedinnewyearhelper

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
