package dev.meloda.shelt.web.admin.panel.screens.users

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.meloda.shelt.web.admin.panel.common.ImmutableList.Companion.toImmutableList
import dev.meloda.shelt.web.admin.panel.common.appViewModel
import dev.meloda.shelt.web.admin.panel.ext.formatDate
import dev.meloda.shelt.web.admin.panel.model.EditKind
import dev.meloda.shelt.web.admin.panel.model.entity.UserEntity
import dev.meloda.shelt.web.admin.panel.util.Utils.humanReadable
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import shelt_admin_panel.composeapp.generated.resources.R
import shelt_admin_panel.composeapp.generated.resources.fort_24px
import shelt_admin_panel.composeapp.generated.resources.refresh_24px
import kotlin.time.Duration.Companion.seconds
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class, ExperimentalMaterial3Api::class, InternalComposeApi::class)
@Composable
fun UsersScreen(viewModel: UsersViewModel = appViewModel()) {
    val scope = rememberCoroutineScope()
    val state by viewModel.state.collectAsStateWithLifecycle()

    var showEditDialog by rememberSaveable {
        mutableStateOf(false)
    }

    if (showEditDialog) {
        UserEditDialog(
            onDismiss = { showEditDialog = false },
            onConfirmClick = {
                scope.launch {
                    val shouldDismiss = viewModel.updateUserDialogConfirmClick()
                    if (shouldDismiss) {
                        showEditDialog = false
                    }
                }
            },
            onCancelClick = {
                showEditDialog = false
                viewModel.updateUserDialogCancelClick()
            },
            updateEditState = viewModel::onEditStateUpdated,
            state = state,
            user = state.users.first { it.id == state.editState?.id },
            nodes = viewModel.nodes.toImmutableList()
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .animateContentSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(48.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Users",
                style = MaterialTheme.typography.headlineSmall
            )

            Row(
                modifier = Modifier.wrapContentSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedVisibility(state.selectedUsers.isNotEmpty()) {
                    Row {
                        IconButton(onClick = { viewModel.onRefreshButtonClicked() }) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = null
                            )
                        }

                        var showEditNodesDialog by rememberSaveable {
                            mutableStateOf(false)
                        }

                        IconButton(
                            onClick = {
                                viewModel.onEditNodesStateUpdated(
                                    UsersEditNodesState(
                                        userIds = state.selectedUsers,
                                        selectedNodes = emptyList(),
                                        editKind = EditKind.ADD
                                    )
                                )

                                showEditNodesDialog = true
                            }
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.fort_24px),
                                contentDescription = null
                            )
                        }

                        if (showEditNodesDialog) {
                            UsersEditNodesDialog(
                                onDismiss = {
                                    showEditNodesDialog = false
                                    viewModel.onUpdateNodesDialogDismissed()
                                },
                                onConfirmClick = {
                                    scope.launch {
                                        val success = viewModel.onUpdateNodesDialogConfirmClicked()
                                        if (success) {
                                            showEditNodesDialog = false
                                        }
                                    }
                                },
                                onCancelClick = {
                                    showEditNodesDialog = false
                                    viewModel.onUpdateNodesDialogCancelClicked()
                                },
                                updateEditState = viewModel::onEditNodesStateUpdated,
                                userNodeRelations = viewModel.usersNodesMap,
                                nodes = viewModel.nodes.toImmutableList(),
                                state = state
                            )
                        }
                    }
                }

                AnimatedVisibility(state.users.isNotEmpty()) {
                    Checkbox(
                        checked = state.isMultiSelecting,
                        onCheckedChange = viewModel::onMultiSelectCheckboxCheckedChange
                    )
                }

                AnimatedVisibility(!state.isLoading) {
                    IconButton(onClick = { viewModel.onRefreshButtonClicked() }) {
                        Icon(
                            painter = painterResource(R.drawable.refresh_24px),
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
                onClick = { viewModel.onConsumeError() },
                label = { Text("Error: ${state.error}") }
            )
        }

        val titles = remember {
            listOf("title", "tgId", "status", "expired", "total", "up", "down")
        }

        val values by rememberUpdatedState { user: UserEntity ->
            listOf(
                user.title,
                user.telegramId?.toString(),
                user.status.name,
                user.expiredAt?.formatDate(true),
                user.totalTraffic?.toString(),
                user.upload.humanReadable(),
                user.download.humanReadable()
            )
        }

        ElevatedCard {
            if (state.users.isEmpty() && !state.isLoading && state.error == null) {
                Text("No users yet.")
            } else {
                LazyColumn(
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                        .fillMaxWidth()
                ) {
                    stickyHeader {
                        Column(modifier = Modifier.background(MaterialTheme.colorScheme.surfaceContainerLow)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().height(48.dp).animateContentSize(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AnimatedVisibility(state.isMultiSelecting) {
                                    val triState = remember(state) {
                                        when {
                                            state.selectedUsers.size == state.users.size -> ToggleableState.On
                                            state.selectedUsers.isEmpty() -> ToggleableState.Off
                                            else -> ToggleableState.Indeterminate
                                        }
                                    }

                                    TriStateCheckbox(
                                        state = triState,
                                        onClick = { viewModel.allSelectorCheckboxChecked(triState) }
                                    )
                                }
                                titles.forEach { title ->
                                    Text(
                                        text = title,
                                        modifier = Modifier.weight(1f),
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                Spacer(modifier = Modifier.width(52.dp))
                            }
                        }

                        AnimatedVisibility(state.users.isNotEmpty()) {
                            HorizontalDivider(thickness = 2.dp)
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }

                    itemsIndexed(
                        items = state.users,
                        key = { _, user -> user.id }
                    ) { index, user ->
                        Row(
                            modifier = Modifier.fillMaxWidth().height(48.dp).animateContentSize(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AnimatedVisibility(state.isMultiSelecting) {
                                Checkbox(
                                    checked = state.selectedUsers.contains(user.id),
                                    onCheckedChange = { isChecked ->
                                        viewModel.onUserChecked(user.id, isChecked)
                                    }
                                )
                            }

                            values(user).forEach { value ->
                                SelectionContainer(modifier = Modifier.weight(1f)) {
                                    Text(text = value ?: "—")
                                }
                            }

                            IconButton(
                                onClick = {
                                    viewModel.onUserEditClicked(user)
                                    showEditDialog = true
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = null
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        if (index != state.users.lastIndex) {
                            HorizontalDivider()
                        }
                    }
                }
            }
        }
    }
}
