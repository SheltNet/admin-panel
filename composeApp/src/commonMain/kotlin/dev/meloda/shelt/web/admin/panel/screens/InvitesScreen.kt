package dev.meloda.shelt.web.admin.panel.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.unit.dp
import dev.meloda.shelt.web.admin.panel.ext.asClipEntry
import dev.meloda.shelt.web.admin.panel.network.Api
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject
import shelt_admin_panel.composeapp.generated.resources.R
import shelt_admin_panel.composeapp.generated.resources.close_small_24px

@Composable
fun InvitesScreen() {
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboard.current

    val api: Api = koinInject()
    var created by rememberSaveable { mutableStateOf<String?>(null) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    var isLoading by rememberSaveable { mutableStateOf(false) }

    val loadLambda: suspend () -> Unit by rememberUpdatedState {
        isLoading = true
        error = try {
            val res = api.createInvite(
                nodeIds = null,
                totalTraffic = null,
                durationDays = null
            ).getOrThrow()
            created = res

            clipboard.setClipEntry(created.orEmpty().asClipEntry())
            null
        } catch (e: Throwable) {
            e.printStackTrace()
            e.message ?: "Failed to create invite"
        } finally {
            isLoading = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
            .animateContentSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(48.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Invites",
                style = MaterialTheme.typography.headlineSmall
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            if (!isLoading && created == null) {
                Button(
                    onClick = { scope.launch { loadLambda.invoke() } }
                ) {
                    Text(text = "Create invite")
                }
            }
            if (isLoading) {
                CircularProgressIndicator()
            }
        }

        if (created != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SelectionContainer { Text(text = "Invite link: $created") }
                IconButton(
                    onClick = { created = null }
                ) {
                    Icon(
                        painter = painterResource(R.drawable.close_small_24px),
                        contentDescription = null
                    )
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
}
