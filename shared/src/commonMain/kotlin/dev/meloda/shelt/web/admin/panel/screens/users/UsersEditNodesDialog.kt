package dev.meloda.shelt.web.admin.panel.screens.users

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.meloda.shelt.web.admin.panel.common.ImmutableList
import dev.meloda.shelt.web.admin.panel.model.EditKind
import dev.meloda.shelt.web.admin.panel.model.NodeLocation
import dev.meloda.shelt.web.admin.panel.model.dto.NodeDto
import dev.meloda.shelt.web.admin.panel.ui.ActionInvokeDismiss
import dev.meloda.shelt.web.admin.panel.ui.MaterialDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsersEditNodesDialog(
    onDismiss: () -> Unit,
    onConfirmClick: () -> Unit,
    onCancelClick: () -> Unit,
    updateEditState: (UsersEditNodesState) -> Unit,
    userNodeRelations: Map<String, List<String>>,
    nodes: ImmutableList<NodeDto>,
    state: UsersScreenState,
) {
    val editState = state.editNodesState ?: return
    val userIds = editState.userIds.ifEmpty { return }

    val miniRelations = userNodeRelations.filter { it.key in userIds }
    val allUsedNodes = miniRelations.values.flatten()

    var nodesToShow by rememberSaveable {
        mutableStateOf(emptyList<NodeDto>())
    }

    LaunchedEffect(editState.editKind) {
        when (editState.editKind) {
            EditKind.ADD -> {
                val duplicates = allUsedNodes.groupBy { it }
                    .filter { it.value.size == userIds.size }
                    .keys

                updateEditState(editState.copy(selectedNodes = emptyList()))

                val nodesToDelete = nodes.filter { it.id in duplicates }.toSet()
                nodesToShow = nodes - nodesToDelete
            }

            EditKind.REMOVE -> {
                val ableToRemove = allUsedNodes.distinct()
                updateEditState(editState.copy(selectedNodes = emptyList()))
                nodesToShow = nodes.filter { it.id in ableToRemove }
            }

            EditKind.REPLACE -> {
                val duplicates = allUsedNodes.groupBy { it }
                    .filter { it.value.size == userIds.size }
                    .keys

                updateEditState(editState.copy(selectedNodes = nodes.filter { it.id in duplicates }.map { it.id }))

                nodesToShow = nodes.toList()
            }
        }
    }


    MaterialDialog(
        onDismissRequest = onDismiss,
        title = "Edit nodes of users",
        confirmText = "Update",
        confirmAction = onConfirmClick,
        cancelText = "Cancel",
        cancelAction = onCancelClick,
        actionInvokeDismiss = ActionInvokeDismiss.Never
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {

            val editOptions = remember {
                EditKind.entries.toList().map(EditKind::name)
            }
            var expanded by remember { mutableStateOf(false) }
            val textFieldState = rememberTextFieldState(EditKind.ADD.name)

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = it }
            ) {
                OutlinedTextField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                    state = textFieldState,
                    readOnly = true,
                    lineLimits = TextFieldLineLimits.SingleLine,
                    label = { Text("Edit kind") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    colors = ExposedDropdownMenuDefaults.textFieldColors(),
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }) {
                    editOptions.forEach { option ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = option,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            },
                            onClick = {
                                textFieldState.setTextAndPlaceCursorAtEnd(option)
                                updateEditState(editState.copy(editKind = EditKind.valueOf(option)))
                                expanded = false
                            },
                            contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                        )
                    }
                }
            }


            Spacer(modifier = Modifier.height(2.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Nodes to ${editState.editKind.name.lowercase()}",
                    style = MaterialTheme.typography.titleMedium
                )

                Row {
                    TextButton(onClick = { updateEditState(editState.copy(selectedNodes = emptyList())) }) {
                        Text(text = "Clear")
                    }

                    TextButton(
                        onClick = {
                            updateEditState(editState.copy(selectedNodes = nodesToShow.map(NodeDto::id).toList()))
                        }
                    ) {
                        Text(text = "Add all")
                    }
                }
            }

            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                nodesToShow.forEach { node ->
                    FilterChip(
                        selected = editState.selectedNodes.contains(node.id),
                        label = { Text(text = "${NodeLocation.valueOf(node.location).flag} ${node.name}") },
                        onClick = {
                            updateEditState(
                                editState.copy(
                                    selectedNodes = editState.selectedNodes.toMutableList().also {
                                        if (it.contains(node.id)) {
                                            it.remove(node.id)
                                        } else {
                                            it.add(node.id)
                                        }
                                    }.toList()
                                )
                            )
                        }
                    )
                }
            }
        }
    }
}
