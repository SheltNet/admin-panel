package dev.meloda.shelt.web.admin.panel.ext

import androidx.compose.ui.platform.ClipEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

fun <T> MutableStateFlow<T>.setValue(function: (T) -> T) {
    val newValue = function(value)
    update { newValue }
}

expect fun String.asClipEntry(): ClipEntry
