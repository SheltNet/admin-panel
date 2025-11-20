package dev.meloda.shelt.web.admin.panel.screens.nodes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.meloda.shelt.web.admin.panel.model.NodeLocation
import dev.meloda.shelt.web.admin.panel.model.dto.NodeDto
import dev.meloda.shelt.web.admin.panel.model.entity.NodeStatus
import dev.meloda.shelt.web.admin.panel.ui.ActionInvokeDismiss
import dev.meloda.shelt.web.admin.panel.ui.MaterialDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NodeEditDialog(
    onDismiss: () -> Unit,
    onConfirmClick: () -> Unit,
    onCancelClick: () -> Unit,
    updateEditState: (NodeEditState) -> Unit,
    state: NodesScreenState,
    node: NodeDto,
) {
    val editState = state.editState ?: return

    MaterialDialog(
        onDismissRequest = onDismiss,
        title = node.innerName,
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
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = editState.name,
                onValueChange = {
                    updateEditState(editState.copy(name = it.trim()))
                },
                label = { Text(text = "Name") },
                singleLine = true
            )

            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = editState.innerName,
                onValueChange = {
                    updateEditState(editState.copy(innerName = it.trim()))
                },
                label = { Text(text = "Inner name") },
                singleLine = true
            )

            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = editState.description.orEmpty(),
                onValueChange = {
                    updateEditState(editState.copy(description = it))
                },
                label = { Text(text = "Description") },
                singleLine = true
            )

            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = editState.ip,
                onValueChange = {
                    updateEditState(editState.copy(ip = it.trim()))
                },
                label = { Text(text = "IP") },
                singleLine = true
            )

            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = editState.apiUrl,
                onValueChange = {
                    updateEditState(editState.copy(apiUrl = it.trim()))
                },
                label = { Text(text = "API URL") },
                singleLine = true
            )

            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = editState.apiPort.toString(),
                onValueChange = {
                    updateEditState(editState.copy(apiPort = it.trim().filter(Char::isDigit).toIntOrNull() ?: 0))
                },
                label = { Text(text = "API Port") },
                singleLine = true
            )

            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = editState.port.toString(),
                onValueChange = {
                    updateEditState(editState.copy(port = it.trim().filter(Char::isDigit).toIntOrNull() ?: 0))
                },
                label = { Text(text = "Port") },
                singleLine = true
            )

            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = editState.url,
                onValueChange = {
                    updateEditState(editState.copy(ip = it.trim()))
                },
                label = { Text(text = "URL") },
                singleLine = true
            )

            val statusOptions = remember {
                NodeStatus.entries.toList().map(NodeStatus::name)
            }
            var statusExpanded by remember { mutableStateOf(false) }
            val statusTextFieldState = rememberTextFieldState(node.status)
            ExposedDropdownMenuBox(
                expanded = statusExpanded,
                onExpandedChange = { statusExpanded = it }
            ) {
                OutlinedTextField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                    state = statusTextFieldState,
                    readOnly = true,
                    lineLimits = TextFieldLineLimits.SingleLine,
                    label = { Text("Status") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) },
                    colors = ExposedDropdownMenuDefaults.textFieldColors(),
                )
                ExposedDropdownMenu(
                    expanded = statusExpanded,
                    onDismissRequest = { statusExpanded = false }) {
                    statusOptions.forEach { option ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = option,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            },
                            onClick = {
                                statusTextFieldState.setTextAndPlaceCursorAtEnd(option)
                                updateEditState(editState.copy(status = option.let(NodeStatus::valueOf)))
                                statusExpanded = false
                            },
                            contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                        )
                    }
                }
            }

            val locationOptions = remember {
                NodeLocation.entries.toList().map(NodeLocation::name)
            }
            var locationExpanded by remember { mutableStateOf(false) }
            val locationTextFieldState = rememberTextFieldState(node.location)
            ExposedDropdownMenuBox(
                expanded = locationExpanded,
                onExpandedChange = { locationExpanded = it }
            ) {
                OutlinedTextField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                    state = locationTextFieldState,
                    readOnly = true,
                    lineLimits = TextFieldLineLimits.SingleLine,
                    label = { Text("Location") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = locationExpanded) },
                    colors = ExposedDropdownMenuDefaults.textFieldColors(),
                )
                ExposedDropdownMenu(
                    expanded = locationExpanded,
                    onDismissRequest = { locationExpanded = false }) {
                    locationOptions.forEach { option ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = option,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            },
                            onClick = {
                                locationTextFieldState.setTextAndPlaceCursorAtEnd(option)
                                updateEditState(editState.copy(location = option.let(NodeLocation::valueOf)))
                                locationExpanded = false
                            },
                            contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                        )
                    }
                }
            }
        }
    }
}
