package dev.meloda.shelt.web.admin.panel.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.unit.dp
import dev.meloda.shelt.web.admin.panel.network.Api
import dev.meloda.shelt.web.admin.panel.network.model.NodeDto
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject
import shelt_admin_panel.composeapp.generated.resources.Res
import shelt_admin_panel.composeapp.generated.resources.refresh_24px
import shelt_admin_panel.composeapp.generated.resources.visibility_24px
import shelt_admin_panel.composeapp.generated.resources.visibility_off_24px

@Composable
fun NodesScreen() {
    val api: Api = koinInject()

    val scope = rememberCoroutineScope()
    var isLoading by rememberSaveable { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    var nodes by rememberSaveable { mutableStateOf<List<NodeDto>>(emptyList()) }

    val loadLambda: suspend () -> Unit by rememberUpdatedState {
        isLoading = true
        error = try {
            val result = api.listNodes()
            nodes = result.getOrThrow()
            null
        } catch (e: Throwable) {
            e.printStackTrace()
            e.message ?: "Failed to load nodes"
        } finally {
            isLoading = false
        }
    }

    LaunchedEffect(Unit) {
        loadLambda.invoke()
    }

    var isBlurred by rememberSaveable {
        mutableStateOf(true)
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(48.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Nodes",
                style = MaterialTheme.typography.headlineSmall
            )

            Row(
                modifier = Modifier.wrapContentSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { isBlurred = !isBlurred }
                ) {
                    Icon(
                        painter = painterResource(
                            if (isBlurred) Res.drawable.visibility_24px
                            else Res.drawable.visibility_off_24px
                        ),
                        contentDescription = null
                    )
                }

                AnimatedVisibility(!isLoading) {
                    IconButton(
                        onClick = { scope.launch { loadLambda.invoke() } }
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.refresh_24px),
                            contentDescription = null
                        )
                    }
                }

                AnimatedVisibility(isLoading) {
                    Box(
                        modifier = Modifier.size(48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp
                        )
                    }
                }
            }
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

        val blurValue by animateDpAsState(
            targetValue = if (isBlurred) 50.dp else 0.dp,
            label = "blur value"
        )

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
                        Text(n.url ?: "—", Modifier.weight(1f).blur(blurValue))
                        Text(n.status ?: "—", Modifier.weight(1f))
                        Text(n.updatedAt ?: "—", Modifier.weight(1f))
                        Button(
                            onClick = {
                                scope.launch {
                                    try {
                                        error = null
                                        val result = api.deployNode(n.id).getOrNull()
                                        if (result != null && result.applied) {
                                            nodes = nodes.map { node ->
                                                if (node.id == n.id) {
                                                    node.copy(status = "ACTIVE")
                                                } else node
                                            }
                                        } else {
                                            error = "Failed to deploy node"
                                            nodes = nodes.map { node ->
                                                if (node.id == n.id) {
                                                    node.copy(status = "ERROR")
                                                } else node
                                            }
                                        }
                                    } catch (t: Throwable) {
                                        t.printStackTrace()
                                        error = t.toString()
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
