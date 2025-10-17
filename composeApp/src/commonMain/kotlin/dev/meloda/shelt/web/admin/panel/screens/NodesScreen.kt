package dev.meloda.shelt.web.admin.panel.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.meloda.shelt.web.admin.panel.model.dto.NodeDto
import dev.meloda.shelt.web.admin.panel.model.entity.NodeStatus
import dev.meloda.shelt.web.admin.panel.network.Api
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject
import shelt_admin_panel.composeapp.generated.resources.*
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds
import kotlin.time.ExperimentalTime

@Serializable
data object NodesScreen

@OptIn(ExperimentalTime::class)
@Composable
fun NodesScreen() {
    val api: Api = koinInject()

    val scope = rememberCoroutineScope()
    var isLoading by rememberSaveable { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    var nodes by rememberSaveable { mutableStateOf<List<NodeDto>>(emptyList()) }
    var loadingNodes by rememberSaveable { mutableStateOf<Set<String>>(setOf()) }

    val loadNodesLambda: suspend () -> Unit by rememberUpdatedState {
        isLoading = true
        error = try {
            val result = api.getNodes()
            nodes = result.getOrThrow()
            null
        } catch (e: Throwable) {
            e.printStackTrace()
            e.message ?: "Failed to load nodes"
        } finally {
            isLoading = false
        }
    }

    val deployAllNodesLambda: suspend () -> Unit by rememberUpdatedState {
        isLoading = true
        loadingNodes = loadingNodes.toMutableSet().also { set ->
            set.addAll(nodes.map { it.id })
        }.toSet()

        error = try {
            val result = api.deployAllNodes()!!
            println("DEPLOY_ALL_RESULT: $result")

            nodes = nodes.map { node ->
                node.copy(
                    status = when {
                        result.failed.any { it.nodeId == node.id } -> NodeStatus.ERROR.name
                        result.success.any { it.nodeId == node.id } -> NodeStatus.ACTIVE.name
                        else -> NodeStatus.UNKNOWN.name
                    }
                )
            }

            null
        } catch (e: Throwable) {
            e.printStackTrace()
            e.message ?: "Failed to deploy all nodes"
        } finally {
            isLoading = false
            loadingNodes = setOf()
        }
    }

    var showHosts by rememberSaveable {
        mutableStateOf(false)
    }

    val deployNode: suspend (nodeId: String) -> Unit by rememberUpdatedState { nodeId ->
        try {
            error = null
            loadingNodes = loadingNodes.toMutableSet().also { it.add(nodeId) }.toSet()
            val result = api.deployNode(nodeId).getOrNull()
            if (result != null && (result.applied || result.sha == result.prevSha)) {
                val updatedNode = api.getNode(nodeId).getOrNull()
                nodes = nodes.map { node ->
                    if (node.id == nodeId) {
                        updatedNode ?: node.copy(
                            status = NodeStatus.ACTIVE.name,
                            updatedAt = Clock.System.now().toString()
                        )
                    } else node
                }
            } else {
                error = "Failed to deploy node"
                nodes = nodes.map { node ->
                    if (node.id == nodeId) {
                        node.copy(status = NodeStatus.ERROR.name)
                    } else node
                }
            }
        } catch (t: Throwable) {
            t.printStackTrace()
            error = t.toString()
        } finally {
            loadingNodes = loadingNodes.toMutableSet().also { it.remove(nodeId) }.toSet()
        }
    }

    LaunchedEffect(Unit) {
        loadNodesLambda.invoke()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .animateContentSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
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
                IconButton(onClick = { showHosts = !showHosts }) {
                    Icon(
                        painter = painterResource(
                            if (showHosts) R.drawable.visibility_24px
                            else R.drawable.visibility_off_24px
                        ),
                        contentDescription = null
                    )
                }

                AnimatedVisibility(!isLoading) {
                    IconButton(onClick = { scope.launch { deployAllNodesLambda.invoke() } }) {
                        Icon(
                            painter = painterResource(R.drawable.arrow_upload_ready_24px),
                            contentDescription = null
                        )
                    }
                }

                AnimatedVisibility(!isLoading) {
                    IconButton(onClick = { scope.launch { loadNodesLambda.invoke() } }) {
                        Icon(
                            painter = painterResource(R.drawable.refresh_24px),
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

        LaunchedEffect(error) {
            if (error != null) {
                delay(5.seconds)
                error = null
            }
        }
        AnimatedVisibility(visible = error != null) {
            AssistChip(
                onClick = { error = null },
                label = { Text("Error: $error") }
            )
        }

        ElevatedCard {
            if (nodes.isEmpty() && !isLoading && error == null) {
                Text(text = "No nodes yet.")
            } else {
                LazyColumn(
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                        .fillMaxWidth()
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth().height(48.dp).animateContentSize(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "name",
                                modifier = Modifier.weight(0.5f),
                                fontWeight = FontWeight.Medium
                            )
                            AnimatedVisibility(
                                visible = showHosts,
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(
                                    text = "host",
                                    fontWeight = FontWeight.Medium
                                )
                            }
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
                    }

                    item {
                        AnimatedVisibility(nodes.isNotEmpty()) {
                            HorizontalDivider(thickness = 2.dp)
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }

                    itemsIndexed(
                        items = nodes,
                        key = { _, node -> node.id }
                    ) { index, node ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .animateContentSize(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = node.name,
                                modifier = Modifier.weight(0.5f)
                            )
                            AnimatedVisibility(
                                visible = showHosts,
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(text = node.url ?: "—")
                            }
                            Text(
                                text = node.status ?: "—",
                                modifier = Modifier.weight(0.2f)
                            )
                            Text(
                                text = node.updatedAt ?: "—",
                                modifier = Modifier.weight(1f)
                            )
                            Box(
                                modifier = Modifier.size(48.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                when {
                                    isLoading -> Unit

                                    loadingNodes.any { it == node.id } -> {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(24.dp),
                                            strokeWidth = 2.dp
                                        )
                                    }

                                    else -> {
                                        IconButton(onClick = { scope.launch { deployNode.invoke(node.id) } }) {
                                            Icon(
                                                painter = painterResource(R.drawable.arrow_upload_ready_24px),
                                                contentDescription = null
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        if (index != nodes.lastIndex) {
                            HorizontalDivider()
                        }
                    }
                }
            }
        }
    }
}
