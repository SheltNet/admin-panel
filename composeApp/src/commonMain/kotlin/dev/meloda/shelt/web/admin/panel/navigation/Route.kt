package dev.meloda.shelt.web.admin.panel.navigation

sealed interface Route {
    data object Dashboard : Route
    data object Users : Route
    data object Nodes : Route
    data object Invites : Route
    data object Settings : Route
}
