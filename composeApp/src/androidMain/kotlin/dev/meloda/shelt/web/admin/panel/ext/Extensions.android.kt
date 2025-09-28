package dev.meloda.shelt.web.admin.panel.ext

import android.content.ClipData
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.toClipEntry

actual fun String.asClipEntry(): ClipEntry {
    return ClipData.newPlainText(this, this).toClipEntry()
}
