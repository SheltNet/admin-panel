package dev.meloda.shelt.web.admin.panel.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.meloda.shelt.web.admin.panel.network.Api
import dev.meloda.shelt.web.admin.panel.network.model.NodeDto
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@Composable
fun NodesScreen() {
    val api: Api = koinInject()

    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var nodes by remember { mutableStateOf<List<NodeDto>>(emptyList()) }

    val loadLambda: suspend () -> Unit by rememberUpdatedState {
        isLoading = true
        error = try {
            nodes = api.listNodes().getOrThrow()
            null
        } catch (e: Throwable) {
            e.message ?: "Failed to load nodes"
        } finally {
            isLoading = false
        }
    }

    LaunchedEffect(true) {
        loadLambda.invoke()
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Nodes", style = MaterialTheme.typography.headlineSmall)
            if (isLoading) CircularProgressIndicator()
        }

        error?.let {
            AssistChip(
                onClick = {
                    error = null
                    scope.launch { loadLambda.invoke() }
                },
                label = { Text("Error: $it") }
            )
        }

        ElevatedCard {
            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("name", Modifier.weight(1f))
                    Text("host", Modifier.weight(1f))
                    Text("status", Modifier.weight(1f))
                    Text("updated_at", Modifier.weight(1f))
                    Spacer(Modifier.width(100.dp))
                }
                nodes.forEach { n ->
                    HorizontalDivider()
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(n.name, Modifier.weight(1f))
                        Text(n.url ?: "—", Modifier.weight(1f))
                        Text(n.status ?: "—", Modifier.weight(1f))
                        Text(n.updatedAt ?: "—", Modifier.weight(1f))
                        Button(
                            onClick = {
                                scope.launch {
                                    try {
                                        api.deployNode(n.id)
                                    } catch (_: Throwable) {
                                    }
                                }
                            }
                        ) {
                            Text("Deploy")
                        }
                    }
                }
                if (nodes.isEmpty() && !isLoading && error == null) {
                    Text("No nodes yet.")
                }
            }
        }
    }
}
