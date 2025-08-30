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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.meloda.shelt.web.admin.panel.network.Api
import dev.meloda.shelt.web.admin.panel.network.model.NodeDto
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject
import shelt_admin_panel.composeapp.generated.resources.*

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

    val toggleNode: suspend (nodeId: String) -> Unit by rememberUpdatedState { nodeId ->
        try {
            error = null
            val result = api.deployNode(nodeId).getOrNull()
            if (result != null && result.applied) {
                nodes = nodes.map { node ->
                    if (node.id == nodeId) {
                        node.copy(status = "ACTIVE")
                    } else node
                }
            } else {
                error = "Failed to deploy node"
                nodes = nodes.map { node ->
                    if (node.id == nodeId) {
                        node.copy(status = "ERROR")
                    } else node
                }
            }
        } catch (t: Throwable) {
            t.printStackTrace()
            error = t.toString()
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

        Spacer(modifier = Modifier.height(8.dp))

        val blurValue by animateDpAsState(
            targetValue = if (isBlurred) 24.dp else 0.dp,
            label = "blur value"
        )

        ElevatedCard {
            Column(
                modifier = Modifier
                    .padding(12.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "name",
                        modifier = Modifier.weight(0.5f),
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "host",
                        modifier = Modifier.weight(1f),
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "status",
                        modifier = Modifier.weight(0.2f),
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "updated_at",
                        modifier = Modifier.weight(1f),
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.width(48.dp))
                }
                nodes.forEach { n ->
                    HorizontalDivider()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = n.name,
                            modifier = Modifier.weight(0.5f)
                        )
                        Text(
                            text = n.url ?: "—",
                            modifier = Modifier.weight(1f).blur(blurValue)
                        )
                        Text(
                            text = n.status ?: "—",
                            modifier = Modifier.weight(0.2f)
                        )
                        Text(
                            text = n.updatedAt ?: "—",
                            modifier = Modifier.weight(1f)
                        )
                        Row {
                            IconButton(onClick = { scope.launch { toggleNode.invoke(n.id) } }) {
                                Icon(
                                    painter = painterResource(Res.drawable.arrow_upload_ready_24px),
                                    contentDescription = null
                                )
                            }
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
