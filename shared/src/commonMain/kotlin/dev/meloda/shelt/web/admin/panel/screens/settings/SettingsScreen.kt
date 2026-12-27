package dev.meloda.shelt.web.admin.panel.screens.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.meloda.shelt.web.admin.panel.settings.model.ThemeMode
import dev.meloda.shelt.web.admin.panel.settings.SettingsController
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import kotlinx.serialization.Serializable

@Serializable
data object SettingsScreen

@Composable
fun SettingsScreen() {
    val scope = rememberCoroutineScope()

    val settingsController: SettingsController = koinInject()
    val settings by settingsController.settings.collectAsStateWithLifecycle()

    var saved by rememberSaveable { mutableStateOf(false) }

    var localUrl by rememberSaveable { mutableStateOf(settings.url.orEmpty()) }
    var localToken by rememberSaveable { mutableStateOf(settings.token.orEmpty()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
            .animateContentSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(48.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineSmall
            )
        }

        Text(
            text = "Dark mode",
            style = MaterialTheme.typography.titleMedium
        )

        SingleChoiceSegmentedButtonRow {
            SegmentedButton(
                selected = settings.themeMode == ThemeMode.Light,
                onClick = { settingsController.updateThemeMode(ThemeMode.Light) },
                shape = RoundedCornerShape(
                    topStart = 4.dp,
                    bottomStart = 4.dp
                ),
                label = { Text(text = "Light") }
            )

            SegmentedButton(
                selected = settings.themeMode == ThemeMode.Dark,
                onClick = { settingsController.updateThemeMode(ThemeMode.Dark) },
                shape = RoundedCornerShape(0.dp),
                label = { Text(text = "Dark") }
            )

            SegmentedButton(
                selected = settings.themeMode == ThemeMode.System,
                onClick = { settingsController.updateThemeMode(ThemeMode.System) },
                shape = RoundedCornerShape(
                    topEnd = 4.dp,
                    bottomEnd = 4.dp
                ),
                label = { Text(text = "System") }
            )
        }

        Text(text = "API", style = MaterialTheme.typography.titleMedium)

        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = localUrl,
            onValueChange = { localUrl = it },
            label = { Text("API Base URL") },
            singleLine = true
        )

        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = localToken,
            onValueChange = { localToken = it },
            label = { Text("Admin Bearer Token") },
            singleLine = true
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    scope.launch {
                        settingsController.updateAppSettings { settings ->
                            settings.copy(url = localUrl, token = localToken)
                        }
                        saved = true
                    }
                }
            ) {
                Text(text = "Save")
            }

            LaunchedEffect(saved) {
                if (saved) {
                    delay(2500)
                    saved = false
                }
            }
            AnimatedVisibility(saved) {
                AssistChip(
                    onClick = { saved = false },
                    label = { Text("Saved ✓") }
                )
            }
        }
    }
}
