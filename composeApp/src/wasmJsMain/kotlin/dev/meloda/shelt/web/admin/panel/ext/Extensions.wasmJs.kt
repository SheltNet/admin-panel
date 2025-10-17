package dev.meloda.shelt.web.admin.panel.ext

import androidx.compose.ui.platform.ClipEntry

actual fun String.asClipEntry(): ClipEntry {
    return ClipEntry.withPlainText(this)
}
