package dev.meloda.shelt.web.admin.panel.ui

import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import kotlinx.browser.window
import org.w3c.dom.events.Event

@Composable
actual fun rememberWindowWidthPx(): Int {
    var width by rememberSaveable { mutableStateOf(window.innerWidth) }
    DisposableEffect(Unit) {
        val listener: (Event) -> Unit = { width = window.innerWidth }
        window.addEventListener("resize", listener)
        onDispose { window.removeEventListener("resize", listener) }
    }
    return width
}
