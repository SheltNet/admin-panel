package dev.meloda.shelt.web.admin.panel.model

import org.jetbrains.compose.resources.DrawableResource

data class NavigationItem(
    val text: String,
    val iconRes: DrawableResource,
    val route: Any,
)
