package dev.meloda.shelt.web.admin.panel.screens.users

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.meloda.shelt.web.admin.panel.common.Field.Missing.asField
import dev.meloda.shelt.web.admin.panel.common.appViewModel
import dev.meloda.shelt.web.admin.panel.ext.formatDate
import dev.meloda.shelt.web.admin.panel.model.NodeLocation
import dev.meloda.shelt.web.admin.panel.model.dto.NodeDto
import dev.meloda.shelt.web.admin.panel.model.dto.UserUpdateDto
import dev.meloda.shelt.web.admin.panel.model.entity.UserEntity
import dev.meloda.shelt.web.admin.panel.model.entity.UserStatus
import dev.meloda.shelt.web.admin.panel.network.Api
import dev.meloda.shelt.web.admin.panel.ui.MaterialDialog
import dev.meloda.shelt.web.admin.panel.util.Utils.humanReadable
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.datetime.*
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject
import shelt_admin_panel.composeapp.generated.resources.R
import shelt_admin_panel.composeapp.generated.resources.refresh_24px
import kotlin.time.Duration.Companion.seconds
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@Serializable
data object UsersScreen

@OptIn(ExperimentalTime::class, ExperimentalMaterial3Api::class, InternalComposeApi::class)
@Composable
fun UsersScreen(viewModel: UsersViewModel = appViewModel()) {
    val api: Api = koinInject()
    val scope = rememberCoroutineScope()
    val state by viewModel.state.collectAsStateWithLifecycle()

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
                        val defSelectedNodes = remember(user) {
                            viewModel.usersNodesMap[user.id].orEmpty()
                        }

                        var selectedNodes by remember(defSelectedNodes) {
                            mutableStateOf(listOf(*defSelectedNodes.toTypedArray()))
                        }

                        val nodes = viewModel.nodes.toList().sortedBy(NodeDto::name)

                        Row(
                            modifier = Modifier.fillMaxWidth().height(48.dp).animateContentSize(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            values(user).forEach { value ->
                                SelectionContainer(modifier = Modifier.weight(1f)) {
                                    Text(text = value ?: "—")
                                }
                            }

                            var showEditDialog by rememberSaveable {
                                mutableStateOf<String?>(null)
                            }

                            IconButton(onClick = { showEditDialog = user.id }) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = null
                                )
                            }

                            if (showEditDialog != null) {
                                var userTitle by rememberSaveable(user.title) {
                                    mutableStateOf(user.title)
                                }

                                var userStatus by rememberSaveable(user.status) {
                                    mutableStateOf(user.status.name)
                                }

                                var userExpiredAtText by rememberSaveable {
                                    mutableStateOf(user.expiredAt?.formatDate(true))
                                }
                                var userExpiredAt by rememberSaveable {
                                    mutableStateOf(user.expiredAt)
                                }

                                var userTotal by rememberSaveable(user.totalTraffic) {
                                    mutableStateOf(user.totalTraffic)
                                }

                                var userUpload by rememberSaveable(user.upload) {
                                    mutableLongStateOf(user.upload)
                                }

                                var userDownload by rememberSaveable(user.download) {
                                    mutableLongStateOf(user.download)
                                }

                                var localTitle by rememberSaveable(user.title) {
                                    mutableStateOf(user.title ?: "Edit user: ${user.id}")
                                }

                                MaterialDialog(
                                    onDismissRequest = { showEditDialog = null },
                                    title = localTitle,
                                    confirmText = "Update",
                                    confirmAction = {
                                        scope.launch {
                                            val loadingJob = scope.launch {
                                                while (isActive) {
                                                    localTitle =
                                                        if (localTitle.endsWith("...")) localTitle.replace("...", "")
                                                        else "$localTitle."
                                                    delay(500)
                                                }
                                            }.also { it.start() }

                                            try {
                                                val updateModel = UserUpdateDto(
                                                    title = userTitle.asField(user.title),
                                                    status = UserStatus.valueOf(userStatus).asField(user.status),
                                                    expiredAt = userExpiredAt.asField(user.expiredAt),
                                                    totalTraffic = userTotal.asField(user.totalTraffic),
                                                    download = userDownload.asField(user.download),
                                                    upload = userUpload.asField(user.upload)
                                                )

                                                if (updateModel.anyUpdate()) {
                                                    // TODO: 17-Oct-25, Danil Nikolaev: move to VM
                                                    api.updateUser(
                                                        id = user.id,
                                                        dto = updateModel
                                                    ).getOrThrow()
                                                }

                                                val oldUserNodeIds = viewModel.usersNodesMap[user.id].orEmpty()
                                                if (oldUserNodeIds != selectedNodes) {
                                                    api.setUserNodes(user.id, selectedNodes)
                                                }

                                                showEditDialog = null
                                            } catch (e: Exception) {
                                                e.printStackTrace()
                                            } finally {
                                                loadingJob.cancel()
                                                localTitle = user.title ?: "Edit user: ${user.id}"
                                            }
                                        }
                                    },
                                    cancelText = "Cancel"
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp)
                                            .padding(bottom = 8.dp),
//                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        OutlinedTextField(
                                            modifier = Modifier.fillMaxWidth(),
                                            value = userTitle.orEmpty(),
                                            onValueChange = { userTitle = it.trim().ifEmpty { null } },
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
                                                            userStatus = option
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
                                                        IconButton(onClick = { userExpiredAt = null }) {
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

                                                    userExpiredAt = instant
                                                    userExpiredAtText = userExpiredAt?.formatDate(true)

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
                                            value = userTotal?.toString().orEmpty(),
                                            onValueChange = {
                                                userTotal = it.filter { char -> char.isDigit() }.toLongOrNull()
                                            },
                                            label = { Text(text = "Total traffic") },
                                            singleLine = true
                                        )
                                        OutlinedTextField(
                                            modifier = Modifier.fillMaxWidth(),
                                            value = userUpload.toString(),
                                            onValueChange = {
                                                userUpload = it.filter { char -> char.isDigit() }.toLongOrNull() ?: 0
                                            },
                                            label = { Text(text = "Upload") },
                                            singleLine = true
                                        )
                                        OutlinedTextField(
                                            modifier = Modifier.fillMaxWidth(),
                                            value = userDownload.toString(),
                                            onValueChange = {
                                                userDownload = it.filter { char -> char.isDigit() }.toLongOrNull() ?: 0
                                            },
                                            label = { Text(text = "Download") },
                                            singleLine = true
                                        )

                                        Spacer(modifier = Modifier.height(2.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(text = "Nodes", style = MaterialTheme.typography.titleMedium)

                                            Row {
                                                TextButton(onClick = { selectedNodes = emptyList() }) {
                                                    Text(text = "Clear")
                                                }

                                                TextButton(
                                                    onClick = {
                                                        selectedNodes = viewModel.nodes.map(NodeDto::id).toList()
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
                                                    selected = selectedNodes.contains(node.id),
                                                    label = { Text(text = "${NodeLocation.valueOf(node.location).flag} ${node.name}") },
                                                    onClick = {
                                                        selectedNodes = selectedNodes.toMutableList().also {
                                                            if (it.contains(node.id)) {
                                                                it.remove(node.id)
                                                            } else {
                                                                it.add(node.id)
                                                            }
                                                        }.toList()
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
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
