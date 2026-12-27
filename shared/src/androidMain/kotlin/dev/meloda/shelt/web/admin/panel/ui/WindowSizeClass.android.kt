package dev.meloda.shelt.web.admin.panel.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue

var windowWidth by mutableIntStateOf(0)

@Composable
actual fun rememberWindowWidthPx(): Int {
    return windowWidth
}
