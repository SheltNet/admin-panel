package dev.meloda.shelt.web.admin.panel.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.meloda.overseerr.settings.model.ThemeMode
import dev.meloda.shelt.web.admin.panel.settings.SettingsController
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@Composable
fun SettingsScreen() {
    val scope = rememberCoroutineScope()

    val settingsController: SettingsController = koinInject()
    val settings = settingsController.settings

    var saved by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineSmall)
        Text("Dark mode", style = MaterialTheme.typography.titleMedium)
        SingleChoiceSegmentedButtonRow {
            SegmentedButton(
                selected = settings.themeMode == ThemeMode.Light,
                onClick = {
                    settingsController.updateThemeMode(ThemeMode.Light)
                },
                shape = RoundedCornerShape(
                    topStart = 4.dp,
                    bottomStart = 4.dp
                ),
                label = {
                    Text(text = "Light")
                }
            )

            SegmentedButton(
                selected = settings.themeMode == ThemeMode.Dark,
                onClick = {
                    settingsController.updateThemeMode(ThemeMode.Dark)
                },
                shape = RoundedCornerShape(0.dp),
                label = {
                    Text(text = "Dark")
                }
            )

            SegmentedButton(
                selected = settings.themeMode == ThemeMode.System,
                onClick = {
                    settingsController.updateThemeMode(ThemeMode.System)
                },
                shape = RoundedCornerShape(
                    topEnd = 4.dp,
                    bottomEnd = 4.dp
                ),
                label = {
                    Text(text = "System")
                }
            )
        }

        Text("API", style = MaterialTheme.typography.titleMedium)

        OutlinedTextField(
            value = settings.url.orEmpty(),
            onValueChange = settingsController::updateUrl,
            label = { Text("API Base URL") },
            singleLine = true
        )
        OutlinedTextField(
            value = settings.token.orEmpty(),
            onValueChange = settingsController::updateToken,
            label = { Text("Admin Bearer Token") },
            singleLine = true
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    scope.launch {
                        settingsController.saveAppSettings()
                        saved = true
                    }
                }
            ) {
                Text("Save")
            }

            if (saved) {
                AssistChip(
                    onClick = {
                        saved = false
                    },
                    label = {
                        Text("Saved ✓")
                    }
                )
            }
        }
        Text("LocalStorage keys: vpn.admin.apiBase, vpn.admin.token", style = MaterialTheme.typography.bodySmall)
    }
}
