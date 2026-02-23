package dev.meloda.shelt.web.admin.panel.network

import dev.meloda.shelt.web.admin.panel.common.DispatchersProvider
import dev.meloda.shelt.web.admin.panel.common.Field.Missing.setIfExists
import dev.meloda.shelt.web.admin.panel.model.*
import dev.meloda.shelt.web.admin.panel.model.dto.*
import dev.meloda.shelt.web.admin.panel.model.entity.UserStatus
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.*
import io.ktor.client.request.*
import io.ktor.client.request.forms.*
import io.ktor.http.*
import kotlinx.coroutines.withContext
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

class Api(
    private val baseClient: HttpClient,
    private val dispatchers: DispatchersProvider,
) {
    private lateinit var client: HttpClient

    var baseUrl: String? = null
    var token: String? = null

    suspend fun getUsers(): ApiResponse<List<UserDto>> = withContext(dispatchers.io) {
        client.get("/api/v1/users").body()
    }

    suspend fun getUsersWithNodes(): ApiResponse<List<UserWithNodeIdsDto>> = withContext(dispatchers.io) {
        client.get("/api/v1/users") {
            url { parameters.append("withNodes", "true") }
        }.body()
    }

    suspend fun setUserStatus(
        id: String,
        status: String,
    ): ApiResponse<Boolean> = withContext(dispatchers.io) {
        client.post("/api/v1/users/$id/status") {
            contentType(ContentType.Application.Json)
            setBody(mapOf("status" to status))
        }.body()
    }

    suspend fun setUserNodes(
        userId: String,
        nodeIds: List<String>,
    ): ApiResponse<SetUserNodesResponse> = withContext(dispatchers.io) {
        client.post("/api/v1/users/$userId/nodes") {
            contentType(ContentType.Application.Json)
            setBody(mapOf("nodeIds" to nodeIds))
        }.body()
    }

    suspend fun setUsersNodes(
        userIds: List<String>,
        nodeIds: List<String>,
    ): ApiResponse<SetUsersNodesResponse> = withContext(dispatchers.io) {
        client.post("/api/v1/users/batch/nodes") {
            contentType(ContentType.Application.Json)
            setBody(mapOf("userIds" to userIds, "nodeIds" to nodeIds))
        }.body()
    }

    suspend fun addUsersNodes(
        userIds: List<String>,
        nodeIds: List<String>,
    ): ApiResponse<SetUsersNodesResponse> = withContext(dispatchers.io) {
        client.put("/api/v1/users/batch/nodes") {
            contentType(ContentType.Application.Json)
            setBody(mapOf("userIds" to userIds, "nodeIds" to nodeIds))
        }.body()
    }

    suspend fun removeUsersNodes(
        userIds: List<String>,
        nodeIds: List<String>,
    ): ApiResponse<SetUsersNodesResponse> = withContext(dispatchers.io) {
        client.delete("/api/v1/users/batch/nodes") {
            contentType(ContentType.Application.Json)
            setBody(mapOf("userIds" to userIds, "nodeIds" to nodeIds))
        }.body()
    }

    @ExperimentalTime
    suspend fun updateUser(
        id: String,
        dto: UserUpdateDto,
    ): ApiResponse<Boolean> = withContext(dispatchers.io) {
        client.patch("/api/v1/users/$id") {
            contentType(ContentType.Application.Json)
            setBody(
                mutableMapOf<String, Any?>().apply {
                    setIfExists("title", dto.title)
                    setIfExists("status", dto.status.mapTo(UserStatus::name))
                    setIfExists("expiredAt", dto.expiredAt.mapTo(Instant::toString))
                    setIfExists("totalTraffic", dto.totalTraffic)
                    setIfExists("download", dto.download)
                    setIfExists("upload", dto.upload)
                    setIfExists("paying", dto.paying)
                    setIfExists("hwIds", dto.hwIds)
                }
            )
        }.body()
    }

    suspend fun updateNode(
        id: String,
        dto: NodeUpdateDto,
    ): ApiResponse<Boolean> = withContext(dispatchers.io) {
        client.patch("/api/v1/nodes/$id") {
            contentType(ContentType.Application.Json)
            setBody(
                mutableMapOf<String, Any?>().apply {
                    setIfExists("name", dto.name)
                    setIfExists("innerName", dto.innerName)
                    setIfExists("description", dto.description)
                    setIfExists("ip", dto.ip)
                    setIfExists("apiUrl", dto.apiUrl)
                    setIfExists("apiPort", dto.apiPort)
                    setIfExists("port", dto.port)
                    setIfExists("url", dto.url)
                    setIfExists("location", dto.location)
                    setIfExists("status", dto.status)
                }
            )
        }.body()
    }

    suspend fun createInvite(
        nodeIds: List<String>?,
        totalTraffic: Long?,
        durationDays: Int?,
        title: String?,
    ): ApiResponse<String> = withContext(dispatchers.io) {
        client.post("/api/v1/invites") {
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
    }

    suspend fun getNodes(nodeIds: List<String>? = null): ApiResponse<List<NodeDto>> = withContext(dispatchers.io) {
        client.get("/api/v1/nodes") {
            nodeIds.takeIf { !(it.isNullOrEmpty()) }?.let { ids ->
                url { parameters.append("nodeIds", ids.joinToString(",")) }
            }
        }.body()
    }

    suspend fun getInvites(): ApiResponse<List<InviteDto>> = withContext(dispatchers.io) {
        client.get("/api/v1/invites").body()
    }

    suspend fun getNode(id: String): ApiResponse<NodeDto?> = withContext(dispatchers.io) {
        client.get("/api/v1/nodes/$id").body()
    }

    suspend fun deployNode(id: String): ApiResponse<ApplyResult?> = withContext(dispatchers.io) {
        client.post("/api/v1/nodes/$id/deploy").body()
    }

    suspend fun deployAllNodes(userId: String? = null): DeployAllResponse? = withContext(dispatchers.io) {
        client.post("/api/v1/nodes/batch/deploy") {
            timeout {
                requestTimeoutMillis = 25000
                socketTimeoutMillis = 25000
            }

            userId?.let { url { parameters.append("userId", userId) } }
        }.body()
    }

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
