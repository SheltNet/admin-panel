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
import net.harawata.appdirs.AppDirsFactory
import org.koin.compose.KoinApplication
import java.awt.Dimension
import java.io.File
import kotlin.math.roundToInt

var windowWidth by mutableStateOf(0)

fun main() = application {
    appDir = AppDirsFactory.getInstance()
        .getUserDataDir("shelt-admin-panel", "1.0.0", "dev.meloda")

    LaunchedEffect(appDir) {
        println("appDir: $appDir")
        File(appDir).mkdirs()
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
        window.minimumSize = Dimension(320, 480)

        KoinApplication(
            application = {
                modules(appModule)
            }
        ) {
            App()
        }
    }
}
