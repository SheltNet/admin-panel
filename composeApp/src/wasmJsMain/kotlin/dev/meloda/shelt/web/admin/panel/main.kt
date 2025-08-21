package dev.meloda.shelt.web.admin.panel

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import dev.meloda.shelt.web.admin.panel.di.appModule
import kotlinx.browser.document
import org.koin.compose.KoinApplication

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    ComposeViewport(document.body!!) {
        KoinApplication(
            application = {
                modules(appModule)
            }
        ) {
            App()
        }
    }
}
