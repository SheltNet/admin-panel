package dev.meloda.shelt.web.admin.panel.network

import dev.meloda.shelt.web.admin.panel.network.model.ApiResponse
import dev.meloda.shelt.web.admin.panel.network.model.ApplyResult
import dev.meloda.shelt.web.admin.panel.network.model.NodeDto
import dev.meloda.shelt.web.admin.panel.network.model.UserDto
import dev.meloda.shelt.web.admin.panel.settings.SettingsController
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.*
import io.ktor.client.request.*
import io.ktor.client.request.forms.*
import io.ktor.http.*

class Api(
    private val settingsController: SettingsController,
    private val baseClient: HttpClient,
) {
    private val baseUrl: String? get() = settingsController.settings.url
    private val token: String? get() = settingsController.settings.token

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

    suspend fun listUsers(): ApiResponse<List<UserDto>> = client.get("/api/v1/users").body()
    suspend fun setUserStatus(id: String, status: String): ApiResponse<Boolean> =
        client.post("/api/v1/users/$id/status") {
            contentType(ContentType.Application.Json)
            setBody(mapOf("status" to status))
        }.body()

    suspend fun createInvite(
        nodeIds: List<String>?,
        totalTraffic: Long?,
        durationDays: Int?,
    ): ApiResponse<String> = client.post("/api/v1/invites") {
        contentType(ContentType.Application.FormUrlEncoded)

        formData {
            nodeIds?.let { append("nodeIds", nodeIds.joinToString(",")) }
            totalTraffic?.let { append("totalTraffic", totalTraffic) }
            durationDays?.let { append("durationDays", durationDays) }
        }
    }.body()

    suspend fun listNodes(): ApiResponse<List<NodeDto>> {
        return client.get("/api/v1/nodes").body()
    }

    suspend fun deployNode(id: String): ApiResponse<ApplyResult?> = client.post("/api/v1/nodes/$id/deploy").body()
}
