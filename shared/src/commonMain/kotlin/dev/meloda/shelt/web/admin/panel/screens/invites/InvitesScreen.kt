package dev.meloda.shelt.web.admin.panel.screens.invites

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.meloda.shelt.web.admin.panel.ext.asClipEntry
import dev.meloda.shelt.web.admin.panel.model.dto.InviteDto
import dev.meloda.shelt.web.admin.panel.network.Api
import dev.meloda.shelt.web.admin.panel.ui.ActionInvokeDismiss
import dev.meloda.shelt.web.admin.panel.ui.MaterialDialog
import io.github.aakira.napier.Napier
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject
import shelt_admin_panel.shared.generated.resources.Res
import shelt_admin_panel.shared.generated.resources.add_24px
import shelt_admin_panel.shared.generated.resources.refresh_24px
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

@Serializable
data object InvitesScreen

@Composable
fun InvitesScreen() {
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboard.current

    val api: Api = koinInject()
    var created by rememberSaveable { mutableStateOf<String?>(null) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    var isLoading by rememberSaveable { mutableStateOf(false) }
    var invites by rememberSaveable { mutableStateOf<List<InviteDto>>(emptyList()) }

    var showCreateAlert by rememberSaveable {
        mutableStateOf(false)
    }
    var inviteTitle by remember(showCreateAlert) { mutableStateOf("") }
    var durationDays by remember(showCreateAlert) { mutableStateOf("") }
    var totalTraffic by remember(showCreateAlert) { mutableStateOf("") }

    val loadInvitesLambda: suspend () -> Unit by rememberUpdatedState {
        isLoading = true
        error = try {
            val result = api.getInvites()
            invites = result.getOrThrow().sortedByDescending { Instant.parse(it.createdAt).toEpochMilliseconds() }
            null
        } catch (e: Exception) {
            Napier.e("Invite loading error", e)
            e.message ?: "Failed to load invites"
        } finally {
            isLoading = false
        }
    }

    val createInviteLambda: suspend () -> Unit by rememberUpdatedState {
        isLoading = true
        error = try {
            val res = api.createInvite(
                nodeIds = null,
                totalTraffic = totalTraffic.trim().ifEmpty { null }?.toLongOrNull(),
                durationDays = durationDays.trim().ifEmpty { null }?.toIntOrNull(),
                title = inviteTitle.trim().ifEmpty { null }
            ).getOrThrow()
            created = res

            clipboard.setClipEntry(created.orEmpty().asClipEntry())
            scope.launch { loadInvitesLambda.invoke() }
            null
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            e.printStackTrace()
            e.message ?: "Failed to create invite"
        } finally {
            isLoading = false
        }
    }

    LaunchedEffect(Unit) {
        loadInvitesLambda.invoke()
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
                text = "Invites",
                style = MaterialTheme.typography.headlineSmall
            )

            Row(
                modifier = Modifier.wrapContentSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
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

                AnimatedVisibility(!isLoading) {
                    IconButton(onClick = { scope.launch { loadInvitesLambda.invoke() } }) {
                        Icon(
                            painter = painterResource(Res.drawable.refresh_24px),
                            contentDescription = null
                        )
                    }
                }

                IconButton(onClick = { showCreateAlert = true }) {
                    Icon(
                        painter = painterResource(Res.drawable.add_24px),
                        contentDescription = null
                    )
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
            listOf(
                "sha256",
                "used",
                "created",
                "updated",
                "expired",
                "attempts",
                "total",
                "days",
                "title"
            )
        }

        val values by rememberUpdatedState { invite: InviteDto ->
            listOf(
                invite.tokenSha256.let { it.take(3) + "..." + it.takeLast(3) },
                invite.usedAt,
                invite.createdAt,
                invite.updatedAt,
                invite.expiredAt,
                invite.attempts.toString(),
                invite.totalTraffic?.toString(),
                invite.configDurationDays?.toString(),
                invite.title
            )
        }

        ElevatedCard {
            if (invites.isEmpty() && !isLoading && error == null) {
                Text(text = "No invites yet.")
            } else {
                LazyColumn(
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                        .fillMaxWidth()
                ) {
                    stickyHeader {
                        Column(modifier = Modifier.background(MaterialTheme.colorScheme.surfaceContainerLow)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().height(48.dp).padding(horizontal = 12.dp),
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
                            AnimatedVisibility(invites.isNotEmpty()) {
                                HorizontalDivider(thickness = 2.dp)
                                Spacer(modifier = Modifier.height(6.dp))
                            }
                        }
                    }

                    itemsIndexed(
                        items = invites,
                        key = { _, invite -> invite.id }
                    ) { index, invite ->
                        Row(
                            modifier = Modifier.fillMaxWidth().height(48.dp).padding(horizontal = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            values(invite).forEach { value ->
                                Text(
                                    text = value ?: "—",
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        if (index != invites.lastIndex) {
                            HorizontalDivider()
                        }
                    }
                }
            }
        }

        if (created != null) {
            MaterialDialog(
                onDismissRequest = { created = null },
                title = "Invitation created",
                text = "And copied to your clipboard",
                confirmText = "OK"
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                ) {
                    SelectionContainer { Text(text = "Invite link: $created") }
                }
            }
        }

        if (error != null) {
            Text(
                text = "Error: $error",
                color = MaterialTheme.colorScheme.error
            )
        }
    }

    if (showCreateAlert) {
        MaterialDialog(
            onDismissRequest = { showCreateAlert = false },
            title = "Create invitation",
            confirmText = "Create",
            confirmAction = {
                // TODO: 02-Oct-25, Danil Nikolaev: validate
                showCreateAlert = false
                scope.launch { createInviteLambda.invoke() }
            },
            cancelText = "Cancel",
            actionInvokeDismiss = ActionInvokeDismiss.IfNoAction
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
                    value = inviteTitle,
                    onValueChange = { inviteTitle = it },
                    label = { Text(text = "Title") },
                    singleLine = true
                )
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = durationDays,
                    onValueChange = { durationDays = it.filter { char -> char.isDigit() } },
                    label = { Text(text = "Duration days") },
                    singleLine = true
                )
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = totalTraffic,
                    onValueChange = { totalTraffic = it.filter { char -> char.isDigit() } },
                    label = { Text(text = "Total traffic") },
                    singleLine = true
                )
            }
        }
    }
}
