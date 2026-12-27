package dev.meloda.shelt.web.admin.panel.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalWindowInfo
import dev.meloda.shelt.web.admin.panel.App
import dev.meloda.shelt.web.admin.panel.ui.windowWidth


class AppActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val width = LocalWindowInfo.current.containerSize.width
            LaunchedEffect(width) {
                windowWidth = width
            }

            App()
        }
    }
}
