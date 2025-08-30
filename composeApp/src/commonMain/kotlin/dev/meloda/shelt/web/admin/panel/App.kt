package dev.meloda.shelt.web.admin.panel

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
    val settings = settingsController.settings

    LaunchedEffect(true) {
        settingsController.loadAppSettings()
    }

    AppTheme(themeMode = settings.themeMode) {
        var route by rememberSaveable { mutableStateOf(Route.DASHBOARD) }

        Scaffold(
            topBar = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    TopAppBar(title = { Text("Shelt Admin Panel") })
                    HorizontalDivider()
                }
            },
            content = { innerPadding ->
                Row(Modifier.fillMaxSize().padding(innerPadding)) {
                    NavigationRail(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        NavigationRailItem(
                            selected = route == Route.DASHBOARD,
                            onClick = { route = Route.DASHBOARD },
                            label = { Text("Dashboard") },
                            icon = {
                                Icon(
                                    painter = painterResource(Res.drawable.dashboard_2_24px),
                                    contentDescription = null
                                )
                            }
                        )
                        NavigationRailItem(
                            selected = route == Route.USERS,
                            onClick = { route = Route.USERS },
                            label = { Text("Users") },
                            icon = {
                                Icon(
                                    painter = painterResource(Res.drawable.accessible_forward_24px),
                                    contentDescription = null
                                )
                            }
                        )
                        NavigationRailItem(
                            selected = route == Route.NODES,
                            onClick = { route = Route.NODES },
                            label = { Text("Nodes") },
                            icon = {
                                Icon(
                                    painter = painterResource(Res.drawable.fort_24px),
                                    contentDescription = null
                                )
                            }
                        )
                        NavigationRailItem(
                            selected = route == Route.INVITES,
                            onClick = { route = Route.INVITES },
                            label = { Text("Invites") },
                            icon = {
                                Icon(
                                    painter = painterResource(Res.drawable.forward_to_inbox_24px),
                                    contentDescription = null
                                )
                            }
                        )
                        NavigationRailItem(
                            selected = route == Route.SETTINGS,
                            onClick = { route = Route.SETTINGS },
                            label = { Text("Settings") },
                            icon = {
                                Icon(
                                    painter = painterResource(Res.drawable.settings_24px),
                                    contentDescription = null
                                )
                            }
                        )
                    }
                    VerticalDivider(modifier = Modifier.width(1.dp).fillMaxHeight())
                    Box(Modifier.weight(1f).fillMaxHeight().padding(16.dp)) {
                        when (route) {
                            Route.DASHBOARD -> DashboardScreen()
                            Route.USERS -> UsersScreen()
                            Route.NODES -> NodesScreen()
                            Route.INVITES -> InvitesScreen()
                            Route.SETTINGS -> SettingsScreen()
                        }
                    }
                }
            }
        )
    }
}
