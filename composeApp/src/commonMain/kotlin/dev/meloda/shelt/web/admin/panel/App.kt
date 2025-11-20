package dev.meloda.shelt.web.admin.panel

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import dev.meloda.shelt.web.admin.panel.model.NavigationItem
import dev.meloda.shelt.web.admin.panel.network.Api
import dev.meloda.shelt.web.admin.panel.settings.SettingsController
import dev.meloda.shelt.web.admin.panel.theme.AppTheme
import dev.meloda.shelt.web.admin.panel.theme.LocalHazeState
import dev.meloda.shelt.web.admin.panel.theme.LocalPadding
import io.github.aakira.napier.DebugAntilog
import io.github.aakira.napier.Napier
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject
import shelt_admin_panel.composeapp.generated.resources.R
import shelt_admin_panel.composeapp.generated.resources.accessible_forward_24px
import shelt_admin_panel.composeapp.generated.resources.dashboard_2_24px
import shelt_admin_panel.composeapp.generated.resources.fort_24px
import shelt_admin_panel.composeapp.generated.resources.forward_to_inbox_24px
import dev.meloda.shelt.web.admin.panel.screens.dashboard.DashboardScreen
import dev.meloda.shelt.web.admin.panel.screens.invites.InvitesScreen
import dev.meloda.shelt.web.admin.panel.screens.nodes.NodesScreen
import dev.meloda.shelt.web.admin.panel.screens.settings.SettingsScreen
import dev.meloda.shelt.web.admin.panel.screens.users.UsersScreen
import dev.meloda.shelt.web.admin.panel.screens.users.UsersDestination
import shelt_admin_panel.composeapp.generated.resources.settings_24px

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App() {
    LaunchedEffect(true) {
        Napier.base(DebugAntilog())
    }

    val startDestination = remember { DashboardScreen }

    val graphBuilder: NavGraphBuilder.() -> Unit = remember {
        {
            composable<DashboardScreen> {
                DashboardScreen()
            }
            composable<UsersDestination> {
                UsersScreen()
            }
            composable<NodesScreen> {
                NodesScreen()
            }
            composable<InvitesScreen> {
                InvitesScreen()
            }
            composable<SettingsScreen> {
                SettingsScreen()
            }
        }
    }

    val navigationItems: List<NavigationItem> = remember {
        listOf(
            NavigationItem("Dashboard", R.drawable.dashboard_2_24px, DashboardScreen),
            NavigationItem("Users", R.drawable.accessible_forward_24px, UsersDestination),
            NavigationItem("Nodes", R.drawable.fort_24px, NodesScreen),
            NavigationItem("Invites", R.drawable.forward_to_inbox_24px, InvitesScreen),
            NavigationItem("Settings", R.drawable.settings_24px, SettingsScreen),
        )
    }

    val navController = rememberNavController()

    var selectedItemIndex by rememberSaveable {
        mutableIntStateOf(navigationItems.indexOfFirst { it.route == startDestination })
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
        Scaffold(
            topBar = {
                Column(modifier = Modifier.fillMaxWidth().height(64.dp)) {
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
                        navigationItems.forEachIndexed { index, item ->
                            NavigationRailItem(
                                selected = selectedItemIndex == index,
                                onClick = {
                                    if (selectedItemIndex != index) {
                                        val currentRoute = navigationItems[selectedItemIndex].route
                                        selectedItemIndex = index
                                        navController.navigate(item.route) {
                                            popUpTo(route = currentRoute) {
                                                inclusive = true
                                            }
                                        }
                                    }
                                },
                                label = { Text(text = item.text) },
                                icon = {
                                    Icon(
                                        painter = painterResource(item.iconRes),
                                        contentDescription = null
                                    )
                                }
                            )
                        }
                    }
                    VerticalDivider(modifier = Modifier.fillMaxHeight())

                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        CompositionLocalProvider(
                            LocalHazeState provides null,
                            LocalPadding provides null
                        ) {
                            NavHost(
                                navController = navController,
                                startDestination = startDestination,
                                enterTransition = { fadeIn(animationSpec = tween(0)) },
                                exitTransition = { fadeOut(animationSpec = tween(0)) },
                                builder = graphBuilder
                            )
                        }
                    }
                }
            }
        )
    }
}
