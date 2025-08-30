package dev.meloda.shelt.web.admin.panel

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.tooling.preview.Preview

var windowWidth by mutableStateOf(0)

class AppActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        appDir = filesDir.path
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

@Preview
@Composable
fun AppPreview() {
    App()
}
