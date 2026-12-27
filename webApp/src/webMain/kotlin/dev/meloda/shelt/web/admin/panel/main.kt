package dev.meloda.shelt.web.admin.panel

import androidx.compose.ui.window.ComposeViewport
import kotlinx.browser.document

fun main() {
    ComposeViewport(requireNotNull(document.body)) {
        App()
    }
}
