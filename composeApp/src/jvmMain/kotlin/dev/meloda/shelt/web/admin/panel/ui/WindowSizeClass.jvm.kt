package dev.meloda.shelt.web.admin.panel.ui

import androidx.compose.runtime.Composable
import dev.meloda.shelt.web.admin.panel.windowWidth

@Composable
actual fun rememberWindowWidthPx(): Int {
    return windowWidth
}
