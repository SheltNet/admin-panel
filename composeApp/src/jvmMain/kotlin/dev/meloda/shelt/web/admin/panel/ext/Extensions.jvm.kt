package dev.meloda.shelt.web.admin.panel.ext

import androidx.compose.ui.platform.ClipEntry
import java.awt.datatransfer.StringSelection

actual fun String.asClipEntry(): ClipEntry {
    return ClipEntry(StringSelection(this))
}
