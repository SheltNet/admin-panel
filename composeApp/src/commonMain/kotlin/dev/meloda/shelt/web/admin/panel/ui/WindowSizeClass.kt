package dev.meloda.shelt.web.admin.panel.ui

import androidx.compose.runtime.Composable

enum class WindowSizeClass { Compact, Medium, Expanded }

@Composable
expect fun rememberWindowWidthPx(): Int

@Composable
fun rememberWindowSizeClass(): WindowSizeClass {
    val width = rememberWindowWidthPx()
    return when {
        width < 600 -> WindowSizeClass.Compact
        width < 840 -> WindowSizeClass.Medium
        else -> WindowSizeClass.Expanded
    }
}
