package dev.meloda.shelt.web.admin.panel.screens.nodes

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.meloda.shelt.web.admin.panel.common.appViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.painterResource
import shelt_admin_panel.shared.generated.resources.Res
import shelt_admin_panel.shared.generated.resources.arrow_upload_ready_24px
import shelt_admin_panel.shared.generated.resources.refresh_24px
import shelt_admin_panel.shared.generated.resources.visibility_24px
import shelt_admin_panel.shared.generated.resources.visibility_off_24px
import kotlin.time.Duration.Companion.seconds
import kotlin.time.ExperimentalTime

@Serializable
data object NodesScreen

@OptIn(ExperimentalTime::class)
@Composable
fun NodesScreen(viewModel: NodesViewModel = appViewModel()) {
    val scope = rememberCoroutineScope()
    val state by viewModel.state.collectAsStateWithLifecycle()

    var showEditDialog by rememberSaveable {
        mutableStateOf(false)
    }

    if (showEditDialog) {
        NodeEditDialog(
            onDismiss = { showEditDialog = false },
            onConfirmClick = {
                scope.launch {
                    val shouldDismiss = viewModel.updateNodeDialogConfirmClicked()
                    if (shouldDismiss) {
                        showEditDialog = false
                    }
                }
            },
            onCancelClick = {
                showEditDialog = false
                viewModel.updateNodeDialogCancelClick()
            },
            updateEditState = viewModel::onEditStateUpdated,
            state = state,
            node = state.nodes.first { it.id == state.editState?.id }
        )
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
                IconButton(onClick = viewModel::onToggleHostsVisibilityButtonClicked) {
                    Icon(
                        painter = painterResource(
                            if (state.showHosts) Res.drawable.visibility_24px
                            else Res.drawable.visibility_off_24px
                        ),
                        contentDescription = null
                    )
                }

                AnimatedVisibility(!state.isLoading) {
                    IconButton(onClick = viewModel::onDeployAllButtonClicked) {
                        Icon(
                            painter = painterResource(Res.drawable.arrow_upload_ready_24px),
                            contentDescription = null
                        )
                    }
                }

                AnimatedVisibility(!state.isLoading) {
                    IconButton(onClick = viewModel::onRefreshButtonClicked) {
                        Icon(
                            painter = painterResource(Res.drawable.refresh_24px),
                            contentDescription = null
                        )
                    }
                }

                AnimatedVisibility(state.isLoading) {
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

        LaunchedEffect(state.error) {
            if (state.error != null) {
                delay(5.seconds)
                viewModel.onConsumeError()
            }
        }
        AnimatedVisibility(visible = state.error != null) {
            AssistChip(
                onClick = viewModel::onConsumeError,
                label = { Text("Error: ${state.error}") }
            )
        }

        ElevatedCard {
            if (state.nodes.isEmpty() && !state.isLoading && state.error == null) {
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
                                visible = state.showHosts,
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
                        AnimatedVisibility(state.nodes.isNotEmpty()) {
                            HorizontalDivider(thickness = 2.dp)
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }

                    itemsIndexed(
                        items = state.nodes,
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
                                visible = state.showHosts,
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(text = node.url)
                            }
                            Text(
                                text = node.status,
                                modifier = Modifier.weight(0.2f)
                            )
                            Text(
                                text = node.updatedAt ?: "—",
                                modifier = Modifier.weight(1f)
                            )
                            Box(
                                modifier = Modifier.height(48.dp).widthIn(min = 48.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                when {
                                    state.isLoading -> Unit

                                    state.deployingNodes.any { it == node.id } -> {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(24.dp),
                                            strokeWidth = 2.dp
                                        )
                                    }

                                    else -> {
                                        Row {
                                            IconButton(
                                                onClick = {
                                                    viewModel.onNodeEditClicked(node)
                                                    showEditDialog = true
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Edit,
                                                    contentDescription = null
                                                )
                                            }
                                            IconButton(onClick = { viewModel.onDeployNodeButtonClicked(node.id) }) {
                                                Icon(
                                                    painter = painterResource(Res.drawable.arrow_upload_ready_24px),
                                                    contentDescription = null
                                                )
                                            }

                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        if (index != state.nodes.lastIndex) {
                            HorizontalDivider()
                        }
                    }
                }
            }
        }
    }
}
