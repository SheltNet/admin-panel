package dev.meloda.shelt.web.admin.panel.network

import dev.meloda.shelt.web.admin.panel.network.model.ApiResponse
import dev.meloda.shelt.web.admin.panel.network.model.InviteResponse
import dev.meloda.shelt.web.admin.panel.network.model.NodeDto
import dev.meloda.shelt.web.admin.panel.network.model.UserDto
import dev.meloda.shelt.web.admin.panel.settings.SettingsController
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.*
import io.ktor.client.request.*

class Api(
    private val settingsController: SettingsController,
    private val baseClient: HttpClient,
) {
    private val baseUrl: String? get() = settingsController.settings.value.url
    private val token: String? get() = settingsController.settings.value.token

    private val client: HttpClient
        get() = baseClient.config {
            defaultRequest {
                baseUrl?.let { url(it) }
                token?.takeIf { it.isNotBlank() }
                    ?.let {
                        header("X-API-KEY", it)
                    }
            }
        }

    suspend fun listUsers(): ApiResponse<List<UserDto>> = client.get("/api/v1/admin/users").body()
    suspend fun setUserStatus(id: String, status: String) {
        client.post("/api/v1/admin/users/$id/status") {
            setBody(mapOf("status" to status))
        }
    }

    suspend fun createInvite(): ApiResponse<InviteResponse> = client.post("/api/v1/admin/invites").body()
    suspend fun listNodes(): ApiResponse<List<NodeDto>> {
        return client.get("/api/v1/admin/nodes").body()
    }

    suspend fun deployNode(id: String) {
        client.post("/api/v1/admin/nodes/$id/deploy")
    }
}
