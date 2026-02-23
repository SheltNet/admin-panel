package dev.meloda.shelt.web.admin.panel.screens.users

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import dev.meloda.shelt.web.admin.panel.common.ImmutableList
import dev.meloda.shelt.web.admin.panel.ext.formatDate
import dev.meloda.shelt.web.admin.panel.model.NodeLocation
import dev.meloda.shelt.web.admin.panel.model.dto.NodeDto
import dev.meloda.shelt.web.admin.panel.model.entity.UserEntity
import dev.meloda.shelt.web.admin.panel.model.entity.UserStatus
import dev.meloda.shelt.web.admin.panel.ui.ActionInvokeDismiss
import dev.meloda.shelt.web.admin.panel.ui.MaterialDialog
import kotlinx.datetime.*
import org.jetbrains.compose.resources.painterResource
import shelt_admin_panel.composeapp.generated.resources.R
import shelt_admin_panel.composeapp.generated.resources.add_24px
import shelt_admin_panel.composeapp.generated.resources.close_24px
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@OptIn(ExperimentalTime::class, ExperimentalMaterial3Api::class)
@Composable
fun UserEditDialog(
    onDismiss: () -> Unit,
    onConfirmClick: () -> Unit,
    onCancelClick: () -> Unit,
    updateEditState: (UserEditState) -> Unit,
    state: UsersScreenState,
    user: UserEntity,
    nodes: ImmutableList<NodeDto>,
) {
    val editState = state.editState ?: return

    var userExpiredAtText by rememberSaveable {
        mutableStateOf(editState.expiredAt?.formatDate(true))
    }

    val dialogTitle by rememberSaveable(user.title) {
        mutableStateOf(user.title ?: "Edit user: ${user.id}")
    }

    MaterialDialog(
        onDismissRequest = onDismiss,
        title = dialogTitle,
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
                value = editState.title.orEmpty(),
                onValueChange = {
                    updateEditState(editState.copy(title = it.trim().ifEmpty { null }))
                },
                label = { Text(text = "Title") },
                singleLine = true
            )

            val options = remember {
                UserStatus.entries.toList().map(UserStatus::name)
            }
            var expanded by remember { mutableStateOf(false) }
            val textFieldState = rememberTextFieldState(user.status.name)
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
                    label = { Text("Status") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    colors = ExposedDropdownMenuDefaults.textFieldColors(),
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }) {
                    options.forEach { option ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = option,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            },
                            onClick = {
                                textFieldState.setTextAndPlaceCursorAtEnd(option)
                                updateEditState(editState.copy(status = option))
                                expanded = false
                            },
                            contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                        )
                    }
                }
            }

            var showDatePickerDialog by rememberSaveable {
                mutableStateOf(false)
            }

            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = userExpiredAtText.orEmpty(),
                onValueChange = {},
                label = { Text(text = "Expired at") },
                singleLine = true,
                readOnly = true,
                trailingIcon = {
                    Row {
                        AnimatedVisibility(
                            userExpiredAtText?.trim().orEmpty().isNotEmpty()
                        ) {
                            IconButton(
                                onClick = {
                                    updateEditState(editState.copy(expiredAt = null))
                                    userExpiredAtText = null
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Clear,
                                    contentDescription = null
                                )
                            }
                        }
                        IconButton(onClick = { showDatePickerDialog = true }) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarToday,
                                contentDescription = null
                            )
                        }
                    }
                }
            )

            if (showDatePickerDialog) {
                val millis =
                    remember(user.expiredAt) { user.expiredAt?.toEpochMilliseconds() }
                val localDateTime = remember(millis) {
                    millis?.let(Instant::fromEpochMilliseconds)
                        ?.toLocalDateTime(TimeZone.currentSystemDefault())
                }
                val datePickerState =
                    rememberDatePickerState(
                        initialSelectedDateMillis = millis,
                        initialDisplayMode = DisplayMode.Input
                    )
                val timePickerState = rememberTimePickerState(
                    initialHour = localDateTime?.hour ?: 0,
                    initialMinute = localDateTime?.minute ?: 0,
                )

                MaterialDialog(
                    onDismissRequest = { showDatePickerDialog = false },
                    confirmText = "Set",
                    confirmAction = {
                        val date = datePickerState.selectedDateMillis
                            ?.let(Instant::fromEpochMilliseconds)
                            ?.toLocalDateTime(TimeZone.UTC)
                            ?.date

                        val localZone = TimeZone.currentSystemDefault()
                        val instant = date
                            ?.atStartOfDayIn(localZone)
                            ?.plus(
                                DateTimePeriod(
                                    hours = timePickerState.hour,
                                    minutes = timePickerState.minute
                                ),
                                localZone
                            )

                        updateEditState(editState.copy(expiredAt = instant))
                        userExpiredAtText = instant?.formatDate(true)

                        showDatePickerDialog = false
                    },
                    cancelText = "Cancel"
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        DatePicker(state = datePickerState)
                        TimePicker(
                            state = timePickerState,
                            layoutType = TimePickerLayoutType.Vertical
                        )
                    }
                }
            }

            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = editState.total?.toString().orEmpty(),
                onValueChange = {
                    updateEditState(editState.copy(total = it.filter { char -> char.isDigit() }.toLongOrNull()))
                },
                label = { Text(text = "Total traffic") },
                singleLine = true
            )
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = editState.upload.toString(),
                onValueChange = {
                    updateEditState(editState.copy(upload = it.filter { char -> char.isDigit() }.toLongOrNull() ?: 0))
                },
                label = { Text(text = "Upload") },
                singleLine = true
            )
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = editState.download.toString(),
                onValueChange = {
                    updateEditState(editState.copy(download = it.filter { char -> char.isDigit() }.toLongOrNull() ?: 0))
                },
                label = { Text(text = "Download") },
                singleLine = true
            )

            var localHwId by rememberSaveable {
                mutableStateOf("")
            }
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = localHwId,
                onValueChange = { localHwId = it },
                label = { Text(text = "New HWID") },
                trailingIcon = {
                    AnimatedVisibility(localHwId.trim().isNotEmpty()) {
                        IconButton(
                            onClick = {
                                localHwId.trim().ifEmpty { null }?.let { id ->
                                    updateEditState(editState.copy(hwIds = editState.hwIds.plus(id)))
                                    localHwId = ""
                                }
                            }
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.add_24px),
                                contentDescription = null
                            )
                        }
                    }
                },
                singleLine = true
            )

            if (editState.hwIds.isNotEmpty()) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    editState.hwIds.forEach { id ->
                        AssistChip(
                            trailingIcon = {
                                Icon(
                                    painter = painterResource(R.drawable.close_24px),
                                    contentDescription = null
                                )
                            },
                            label = { Text(text = id) },
                            onClick = {
                                updateEditState(editState.copy(hwIds = editState.hwIds.minus(id)))
                            }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = { updateEditState(editState.copy(paying = !editState.paying)) }),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Checkbox(
                    checked = editState.paying,
                    onCheckedChange = { isChecked ->
                        updateEditState(editState.copy(paying = isChecked))
                    }
                )

                Text(text = "Paying")
            }

            Spacer(modifier = Modifier.height(2.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Nodes", style = MaterialTheme.typography.titleMedium)

                Row {
                    TextButton(onClick = { updateEditState(editState.copy(selectedNodes = emptyList())) }) {
                        Text(text = "Clear")
                    }

                    TextButton(
                        onClick = {
                            updateEditState(editState.copy(selectedNodes = nodes.map(NodeDto::id).toList()))
                        }
                    ) {
                        Text(text = "Add all")
                    }
                }
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                nodes.forEach { node ->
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
