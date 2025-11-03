package dev.meloda.shelt.web.admin.panel.ext

import androidx.compose.ui.platform.ClipEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

fun <T> MutableStateFlow<T>.setValue(function: (T) -> T) {
    val newValue = function(value)
    update { newValue }
}

expect fun String.asClipEntry(): ClipEntry

@OptIn(ExperimentalTime::class)
fun Instant.formatDate(local: Boolean = false): String {
    val localDateTime = this.toLocalDateTime(
        if (local) TimeZone.currentSystemDefault()
        else TimeZone.UTC
    )

    val date = localDateTime.date
    val day = date.day
    val month = date.month.number
    val year = date.year

    val time = localDateTime.time
    val hour = time.hour
    val minute = time.minute
    val second = time.second

    return "${day.preZero()}.${month.preZero()}.${year} ${hour.preZero()}:${minute.preZero()}:${second.preZero()}"
}

fun Int.preZero(): String {
    return if (this < 10) "0$this" else "$this"
}
