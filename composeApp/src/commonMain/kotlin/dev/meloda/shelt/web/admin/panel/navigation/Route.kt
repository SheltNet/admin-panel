package dev.meloda.shelt.web.admin.panel.navigation

//
//@Serializable
//sealed interface Route {
//
//    @Serializable
//    data object Dashboard : Route
//
//    @Serializable
//    data object Users : Route
//
//    @Serializable
//    data object Nodes : Route
//
//    @Serializable
//    data object Invites : Route
//
//    @Serializable
//    data object Settings : Route
//}


enum class Route {
    DASHBOARD,
    USERS,
    NODES,
    INVITES,
    SETTINGS
}
