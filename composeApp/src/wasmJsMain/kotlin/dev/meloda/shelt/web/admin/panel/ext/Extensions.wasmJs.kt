package dev.meloda.shelt.web.admin.panel.ext

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.ClipEntry

@OptIn(ExperimentalComposeUiApi::class, ExperimentalWasmJsInterop::class)
actual fun String.asClipEntry(): ClipEntry {
    return ClipEntry.withPlainText(this)
}
