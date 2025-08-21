package dev.meloda.shelt.web.admin.panel

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.meloda.shelt.web.admin.panel.navigation.Route
import dev.meloda.shelt.web.admin.panel.screens.*
import dev.meloda.shelt.web.admin.panel.settings.SettingsController
import dev.meloda.shelt.web.admin.panel.theme.AppTheme
import io.github.aakira.napier.DebugAntilog
import io.github.aakira.napier.Napier
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject
import shelt_admin_panel.composeapp.generated.resources.*

var appDir: String = ""

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App() {
    LaunchedEffect(true) {
        Napier.base(DebugAntilog())
    }

    val settingsController: SettingsController = koinInject()
    val settings by settingsController.settings

    LaunchedEffect(true) {
        settingsController.loadAppSettings()
    }

    AppTheme(themeMode = settings.themeMode) {
        var route by rememberSaveable { mutableStateOf<Route>(Route.Dashboard) }

        Scaffold(
            topBar = { TopAppBar(title = { Text("Shelt Admin Panel") }) },
            content = { inner ->
                Row(Modifier.fillMaxSize().padding(inner)) {
                    NavigationRail {
                        NavigationRailItem(
                            selected = route is Route.Dashboard,
                            onClick = { route = Route.Dashboard },
                            label = { Text("Dashboard") },
                            icon = {
                                Icon(
                                    painter = painterResource(Res.drawable.dashboard_2_24px),
                                    contentDescription = null
                                )
                            }
                        )
                        NavigationRailItem(
                            selected = route is Route.Users,
                            onClick = { route = Route.Users },
                            label = { Text("Users") },
                            icon = {
                                Icon(
                                    painter = painterResource(Res.drawable.accessible_forward_24px),
                                    contentDescription = null
                                )
                            }
                        )
                        NavigationRailItem(
                            selected = route is Route.Nodes,
                            onClick = { route = Route.Nodes },
                            label = { Text("Nodes") },
                            icon = {
                                Icon(
                                    painter = painterResource(Res.drawable.fort_24px),
                                    contentDescription = null
                                )
                            }
                        )
                        NavigationRailItem(
                            selected = route is Route.Invites,
                            onClick = { route = Route.Invites },
                            label = { Text("Invites") },
                            icon = {
                                Icon(
                                    painter = painterResource(Res.drawable.forward_to_inbox_24px),
                                    contentDescription = null
                                )
                            }
                        )
                        NavigationRailItem(
                            selected = route is Route.Settings,
                            onClick = { route = Route.Settings },
                            label = { Text("Settings") },
                            icon = {
                                Icon(
                                    painter = painterResource(Res.drawable.settings_24px),
                                    contentDescription = null
                                )
                            }
                        )
                    }
                    HorizontalDivider(modifier = Modifier.width(1.dp).fillMaxHeight())
                    Box(Modifier.weight(1f).fillMaxHeight().padding(16.dp)) {
                        when (route) {
                            Route.Dashboard -> DashboardScreen()
                            Route.Users -> UsersScreen()
                            Route.Nodes -> NodesScreen()
                            Route.Invites -> InvitesScreen()
                            Route.Settings -> SettingsScreen()
                        }
                    }
                }
            }
        )
    }
}
