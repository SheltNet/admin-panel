package dev.meloda.shelt.web.admin.panel

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.meloda.shelt.web.admin.panel.navigation.Route
import dev.meloda.shelt.web.admin.panel.network.Api
import dev.meloda.shelt.web.admin.panel.screens.*
import dev.meloda.shelt.web.admin.panel.settings.SettingsController
import dev.meloda.shelt.web.admin.panel.theme.AppTheme
import io.github.aakira.napier.DebugAntilog
import io.github.aakira.napier.Napier
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject
import shelt_admin_panel.composeapp.generated.resources.R
import shelt_admin_panel.composeapp.generated.resources.accessible_forward_24px
import shelt_admin_panel.composeapp.generated.resources.dashboard_2_24px
import shelt_admin_panel.composeapp.generated.resources.fort_24px
import shelt_admin_panel.composeapp.generated.resources.forward_to_inbox_24px
import shelt_admin_panel.composeapp.generated.resources.settings_24px

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App() {
    LaunchedEffect(true) {
        Napier.base(DebugAntilog())
    }

    val api: Api = koinInject()

    val settingsController: SettingsController = koinInject()
    val settings by settingsController.settings.collectAsStateWithLifecycle()

    LaunchedEffect(true) {
        settingsController.loadAppSettings()
    }

    LaunchedEffect(settings.url, settings.token) {
        if (settings.url != null) {
            api.baseUrl = settings.url
        }
        if (settings.token != null) {
            api.token = settings.token
        }
        api.updateClient()
    }

    AppTheme(themeMode = settings.themeMode) {
        var route by rememberSaveable { mutableStateOf(Route.DASHBOARD) }

        Scaffold(
            topBar = {
                Column(modifier = Modifier.fillMaxWidth().height(64.dp).statusBarsPadding()) {
                    Text(
                        text = "Shelt Admin Panel",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.fillMaxSize().padding(start = 16.dp),
                        lineHeight = 64.sp
                    )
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
                                    painter = painterResource(R.drawable.dashboard_2_24px),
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
                                    painter = painterResource(R.drawable.accessible_forward_24px),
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
                                    painter = painterResource(R.drawable.fort_24px),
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
                                    painter = painterResource(R.drawable.forward_to_inbox_24px),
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
                                    painter = painterResource(R.drawable.settings_24px),
                                    contentDescription = null
                                )
                            }
                        )
                    }
                    VerticalDivider(modifier = Modifier.fillMaxHeight())

                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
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
