package dev.meloda.shelt.web.admin.panel.ext

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.ClipEntry
import java.awt.datatransfer.StringSelection

@OptIn(ExperimentalComposeUiApi::class)
actual fun String.asClipEntry(): ClipEntry {
//    return ClipEntry(StringSelection(this))
    // TODO: 05-Nov-25, Danil Nikolaev: fix
    return ClipEntry()
}
