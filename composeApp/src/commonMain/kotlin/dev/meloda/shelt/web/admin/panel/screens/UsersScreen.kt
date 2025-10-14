package dev.meloda.shelt.web.admin.panel.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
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
import dev.meloda.shelt.web.admin.panel.common.Field.Missing.asField
import dev.meloda.shelt.web.admin.panel.model.dto.UserDto
import dev.meloda.shelt.web.admin.panel.model.dto.UserUpdateDto
import dev.meloda.shelt.web.admin.panel.model.entity.UserEntity
import dev.meloda.shelt.web.admin.panel.model.entity.UserStatus
import dev.meloda.shelt.web.admin.panel.network.Api
import dev.meloda.shelt.web.admin.panel.ui.MaterialDialog
import dev.meloda.shelt.web.admin.panel.util.Utils.humanReadable
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject
import shelt_admin_panel.composeapp.generated.resources.R
import shelt_admin_panel.composeapp.generated.resources.refresh_24px
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@OptIn(ExperimentalTime::class)
fun Instant.formatDate(): String {
    val localDateTime = this.toLocalDateTime(TimeZone.currentSystemDefault())

    val date = localDateTime.date
    val day = date.day
    val month = date.month.number
    val year = date.year

    val time = localDateTime.time
    val hour = time.hour
    val minute = time.minute
    val second = time.second

    return "${day.preZero()}.${month.preZero()}.${year} ${hour.preZero()}:${minute.preZero()}:${second.preZero()}"
}

fun Int.preZero(): String {
    return if (this < 10) "0$this" else "$this"
}

@OptIn(ExperimentalTime::class, ExperimentalMaterial3Api::class)
@Composable
fun UsersScreen() {
    val api: Api = koinInject()
    val scope = rememberCoroutineScope()
    var isLoading by rememberSaveable { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    var users by rememberSaveable { mutableStateOf<List<UserEntity>>(emptyList()) }

    val loadLambda: suspend () -> Unit by rememberUpdatedState {
        isLoading = true
        error = try {
            users = api.getUsers().getOrThrow().sortedBy(UserDto::title).map(UserDto::mapToEntity)
            null
        } catch (e: Throwable) {
            e.message ?: "Failed to load users"
        } finally {
            isLoading = false
        }
    }

    LaunchedEffect(Unit) {
        loadLambda.invoke()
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
                AnimatedVisibility(!isLoading) {
                    IconButton(onClick = { scope.launch { loadLambda.invoke() } }) {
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

        val titles = remember {
            listOf("title", "tgId", "status", "expired", "total", "up", "down")
        }

        val values by rememberUpdatedState { user: UserEntity ->
            listOf(
                user.title,
                user.telegramId?.toString(),
                user.status.name,
                user.expiredAt?.toString(),
                user.totalTraffic?.toString(),
                user.upload.humanReadable(),
                user.download.humanReadable()
            )
        }

        ElevatedCard {
            if (users.isEmpty() && !isLoading && error == null) {
                Text("No users yet.")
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

                    item {
                        AnimatedVisibility(users.isNotEmpty()) {
                            HorizontalDivider(thickness = 2.dp)
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }

                    itemsIndexed(
                        items = users,
                        key = { _, user -> user.id }
                    ) { index, user ->
                        Row(
                            modifier = Modifier.fillMaxWidth().height(48.dp).animateContentSize(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            values(user).forEach { value ->
                                Text(
                                    text = value ?: "—",
                                    modifier = Modifier.weight(1f)
                                )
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

                                var userExpiredAt by rememberSaveable(user.expiredAt) {
                                    mutableStateOf(user.expiredAt?.formatDate())
                                }

                                var userTotal by rememberSaveable(user.totalTraffic) {
                                    mutableStateOf(user.totalTraffic)
                                }

                                var userUpload by rememberSaveable(user.upload) {
                                    mutableStateOf(user.upload)
                                }

                                var userDownload by rememberSaveable(user.download) {
                                    mutableStateOf(user.download)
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
                                                    expiredAt = userExpiredAt
                                                        ?.let {
                                                            val dateTime = it.split(" ")
                                                            val (day, month, year) = dateTime[0].split(".").map{it.toInt()}
                                                            val (hour, minute, second) = dateTime[1].split(":").map{it.toInt()}

                                                            "$year-${month.preZero()}-${day.preZero()}T${hour.preZero()}:${minute.preZero()}:${second.preZero()}Z"
                                                        }
                                                        ?.let(Instant::parse)
                                                        .asField(user.expiredAt),
                                                    totalTraffic = userTotal.asField(user.totalTraffic),
                                                    download = userDownload.asField(user.download),
                                                    upload = userUpload.asField(user.upload)
                                                )

                                                api.updateUser(
                                                    user.id,
                                                    updateModel
                                                ).getOrThrow()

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
                                        horizontalAlignment = Alignment.CenterHorizontally,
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
                                            value = userExpiredAt.orEmpty(),
                                            onValueChange = { userExpiredAt = it.trim() },
                                            label = { Text(text = "Expired at") },
                                            singleLine = true,
                                            readOnly = true,
                                            trailingIcon = {
                                                Row {
                                                    AnimatedVisibility(
                                                        userExpiredAt?.trim().orEmpty().isNotEmpty()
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
                                                    userExpiredAt = datePickerState.selectedDateMillis
                                                        ?.let(Instant::fromEpochMilliseconds)
                                                        ?.plus(timePickerState.hour.hours)
                                                        ?.plus(timePickerState.minute.minutes)
                                                        ?.formatDate()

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
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        if (index != users.lastIndex) {
                            HorizontalDivider()
                        }
                    }
                }
            }
        }
    }
}
