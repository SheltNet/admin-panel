package dev.meloda.shelt.web.admin.panel.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.meloda.shelt.web.admin.panel.network.Api
import dev.meloda.shelt.web.admin.panel.network.model.UserDto
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@Composable
fun UsersScreen() {
    val api: Api = koinInject()
    val scope = rememberCoroutineScope()
    var isLoading by rememberSaveable { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    var users by rememberSaveable { mutableStateOf<List<UserDto>>(emptyList()) }

    LaunchedEffect(Unit) {
        isLoading = true
        error = try {
            users = api.listUsers().getOrThrow()
            null
        } catch (e: Throwable) {
            e.message ?: "Failed to load users"
        } finally {
            isLoading = false
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Users", style = MaterialTheme.typography.headlineSmall)
            if (isLoading) CircularProgressIndicator()
        }
        error?.let { AssistChip(onClick = { /* noop */ }, label = { Text("Error: $it") }) }

        ElevatedCard {
            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("tg_id", Modifier.weight(1f))
                    Text("status", Modifier.weight(1f))
                    Text("expires_at", Modifier.weight(1f))
                    Text("totalGB", Modifier.weight(1f))
                    Spacer(Modifier.width(100.dp))
                }
                users.forEach { u ->
                    HorizontalDivider()
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(u.telegramId?.toString() ?: "—", Modifier.weight(1f))
                        Text(u.state.toString(), Modifier.weight(1f))
                        Text(u.expiresAt ?: "—", Modifier.weight(1f))
                        Text(u.totalGB?.toString() ?: "—", Modifier.weight(1f))
                        Button(onClick = {
                            scope.launch {
                                try {
                                    api.setUserStatus(u.id, if (u.state == 0) "blocked" else "active")
                                } catch (_: Throwable) {
                                }
                            }
                        }) { Text("Toggle") }
                    }
                }
                if (users.isEmpty() && !isLoading && error == null) {
                    Text("No users yet.")
                }
            }
        }
    }
}
