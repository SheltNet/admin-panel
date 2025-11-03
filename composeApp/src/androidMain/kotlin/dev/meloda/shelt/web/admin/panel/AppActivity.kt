package dev.meloda.shelt.web.admin.panel

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalWindowInfo
import dev.meloda.shelt.web.admin.panel.common.LocalRootViewModelStoreOwner

var windowWidth by mutableIntStateOf(0)

class AppActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val width = LocalWindowInfo.current.containerSize.width
            LaunchedEffect(width) {
                windowWidth = width
            }

            CompositionLocalProvider(LocalRootViewModelStoreOwner provides this) {
                App()
            }
        }
    }
}
