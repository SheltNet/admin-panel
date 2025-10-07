package dev.meloda.shelt.web.admin.panel

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import dev.meloda.shelt.web.admin.panel.di.appModule
import io.github.aakira.napier.Napier
import org.koin.compose.KoinApplication
import java.awt.Dimension
import kotlin.math.roundToInt

var windowWidth by mutableStateOf(0)

fun main() = application {
    Thread.setDefaultUncaughtExceptionHandler { _, e ->
        Napier.e("Error occurred", e)

//        Dialog(Frame("ERROR"), e.message ?: "Error").apply {
//            layout = FlowLayout()
//            val label = Label(e.message)
//            add(label)
//            val button = Button("OKE").apply {
//                addActionListener { dispose() }
//            }
//            add(button)
//            setSize(300, 300)
//            isVisible = true
//        }
    }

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

        KoinApplication(
            application = {
                modules(appModule)
            }
        ) {
            App()
        }
    }
}
