package dev.meloda.shelt.web.admin.panel

actual fun getPlatform(): Platform = object : Platform {
    override val name: String = "Android"
}
