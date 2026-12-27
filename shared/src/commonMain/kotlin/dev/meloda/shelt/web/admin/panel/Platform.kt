package dev.meloda.shelt.web.admin.panel

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
