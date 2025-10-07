package dev.meloda.shelt.web.admin.panel.network

import dev.meloda.shelt.web.admin.panel.network.model.*
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.*
import io.ktor.client.request.*
import io.ktor.client.request.forms.*
import io.ktor.http.*

class Api(private val baseClient: HttpClient) {

    private lateinit var client: HttpClient

    var baseUrl: String? = null
    var token: String? = null

    suspend fun getUsers(): ApiResponse<List<UserDto>> = client.get("/api/v1/users").body()

    suspend fun setUserStatus(id: String, status: String): ApiResponse<Boolean> =
        client.post("/api/v1/users/$id/status") {
            contentType(ContentType.Application.Json)
            setBody(mapOf("status" to status))
        }.body()

    suspend fun createInvite(
        nodeIds: List<String>?,
        totalTraffic: Long?,
        durationDays: Int?,
        title: String?,
    ): ApiResponse<String> = client.post("/api/v1/invites") {
        contentType(ContentType.Application.FormUrlEncoded)

        setBody(
            FormDataContent(
                Parameters.build {
                    nodeIds?.let { append("nodeIds", nodeIds.joinToString(",")) }
                    totalTraffic?.let { append("totalTraffic", totalTraffic.toString()) }
                    durationDays?.let { append("durationDays", durationDays.toString()) }
                    title?.let { append("title", title) }
                }
            )
        )
    }.body()

    suspend fun getNodes(): ApiResponse<List<NodeDto>> {
        return client.get("/api/v1/nodes").body()
    }

    suspend fun getInvites(): ApiResponse<List<InviteDto>> {
        return client.get("/api/v1/invites").body()
    }

    suspend fun getNode(id: String): ApiResponse<NodeDto?> = client.get("/api/v1/nodes/$id").body()

    suspend fun deployNode(id: String): ApiResponse<ApplyResult?> = client.post("/api/v1/nodes/$id/deploy").body()

    suspend fun deployAllNodes(userId: String? = null): DeployAllResponse? =
        client.post("/api/v1/nodes/batch/deploy") {
            timeout {
                requestTimeoutMillis = 25000
                socketTimeoutMillis = 25000
            }

            userId?.let { url { parameters.append("userId", userId) } }
        }.body()

    fun updateClient() {
        client = baseClient.config {
            install(HttpTimeout)
            defaultRequest {
                baseUrl?.let { url(it) }
                token?.takeIf { it.isNotBlank() }?.let { header("X-API-KEY", it) }
            }
        }
    }
}
