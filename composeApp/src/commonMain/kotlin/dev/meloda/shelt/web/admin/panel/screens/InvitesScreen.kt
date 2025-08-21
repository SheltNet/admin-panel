package dev.meloda.shelt.web.admin.panel.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import dev.meloda.shelt.web.admin.panel.network.Api
import org.koin.compose.koinInject

@Composable
fun InvitesScreen() {
    val api: Api = koinInject()
    val scope = rememberCoroutineScope()
    var created by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Invites", style = MaterialTheme.typography.headlineSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                scope.launch {
                    error = null
                    try {
                        val res = api.createInvite().getOrThrow()
                        created = res.token
                    } catch (e: Throwable) {
                        error = e.message ?: "Failed to create invite"
                    }
                }
            }) { Text("Create invite") }
        }
        created?.let { SelectionContainer { Text("Token: $it") } }
        error?.let { Text("Error: $it", color = MaterialTheme.colorScheme.error) }
    }
}
