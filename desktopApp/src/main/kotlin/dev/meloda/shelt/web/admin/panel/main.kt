package dev.meloda.shelt.web.admin.panel

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import dev.meloda.shelt.web.admin.panel.ui.windowWidth
import java.awt.Dimension
import kotlin.math.roundToInt

fun main() = application {
    val density = LocalDensity.current
    val windowState = rememberWindowState(width = 1000.dp, height = 600.dp)

    LaunchedEffect(windowState.size) {
        windowWidth = with(density) {
            windowState.size.width.toPx().roundToInt()
        }
    }

    Window(
        title = "Shelt Admin Panel",
        state = windowState,
        onCloseRequest = ::exitApplication
    ) {
        LaunchedEffect(Unit) {
            window.minimumSize = Dimension(320, 480)
        }

        App()
    }
}
