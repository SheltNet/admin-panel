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
import dev.meloda.shelt.web.admin.panel.network.Api
import dev.meloda.shelt.web.admin.panel.network.model.UserDto
import dev.meloda.shelt.web.admin.panel.util.Utils.humanReadable
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject
import shelt_admin_panel.composeapp.generated.resources.R
import shelt_admin_panel.composeapp.generated.resources.refresh_24px
import kotlin.time.Duration.Companion.seconds

@Composable
fun UsersScreen() {
    val api: Api = koinInject()
    val scope = rememberCoroutineScope()
    var isLoading by rememberSaveable { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    var users by rememberSaveable { mutableStateOf<List<UserDto>>(emptyList()) }

    val loadLambda: suspend () -> Unit by rememberUpdatedState {
        isLoading = true
        error = try {
            users = api.getUsers().getOrThrow().sortedBy(UserDto::title)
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

        val values by rememberUpdatedState { user: UserDto ->
            listOf(
                user.title,
                user.telegramId?.toString(),
                user.status,
                user.expiredAt,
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

                            var localChecked by rememberSaveable { mutableStateOf(user.status == "ACTIVE") }

                            Switch(
                                checked = localChecked,
                                onCheckedChange = { checked ->
                                    localChecked = checked

                                    scope.launch {
                                        try {
                                            val newStatus = if (user.status == "BLOCKED") "ACTIVE" else "BLOCKED"
                                            val response = api.setUserStatus(user.id, newStatus)
                                            val isSuccess = response.getOrThrow()
                                            error = if (isSuccess) null else "Failed to toggle user status"

                                            if (isSuccess) {
                                                users = users.toMutableList()
                                                    .map { user ->
                                                        if (user.id == user.id) {
                                                            user.copy(status = newStatus)
                                                        } else {
                                                            user
                                                        }
                                                    }

                                                val deployResponse = api.deployAllNodes(userId = user.id)
                                                error =
                                                    if (deployResponse != null) null else "Failed to deploy user's nodes"

                                                if (deployResponse == null) {
                                                    localChecked = !localChecked
                                                }
                                            } else {
                                                localChecked = !localChecked
                                            }
                                        } catch (e: Exception) {
                                            localChecked = !localChecked
                                            e.printStackTrace()
                                            error = e.toString()
                                        }
                                    }
                                }
                            )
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
