package dev.meloda.shelt.web.admin.panel.network

import dev.meloda.shelt.web.admin.panel.common.DispatchersProvider
import dev.meloda.shelt.web.admin.panel.common.Field.Missing.setIfExists
import dev.meloda.shelt.web.admin.panel.model.ApiResponse
import dev.meloda.shelt.web.admin.panel.model.ApplyResult
import dev.meloda.shelt.web.admin.panel.model.DeployAllResponse
import dev.meloda.shelt.web.admin.panel.model.dto.InviteDto
import dev.meloda.shelt.web.admin.panel.model.dto.NodeDto
import dev.meloda.shelt.web.admin.panel.model.dto.UserDto
import dev.meloda.shelt.web.admin.panel.model.dto.UserUpdateDto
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
    private val dispatchersProvider: DispatchersProvider,
) {
    private lateinit var client: HttpClient

    var baseUrl: String? = null
    var token: String? = null

    suspend fun getUsers(): ApiResponse<List<UserDto>> = withContext(dispatchersProvider.io) {
        client.get("/api/v1/users").body()
    }

    suspend fun setUserStatus(id: String, status: String): ApiResponse<Boolean> = withContext(dispatchersProvider.io) {
        client.post("/api/v1/users/$id/status") {
            contentType(ContentType.Application.Json)
            setBody(mapOf("status" to status))
        }.body()
    }

    @ExperimentalTime
    suspend fun updateUser(id: String, dto: UserUpdateDto): ApiResponse<Boolean> = withContext(dispatchersProvider.io) {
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
                }
            )
        }.body()
    }

    suspend fun createInvite(
        nodeIds: List<String>?,
        totalTraffic: Long?,
        durationDays: Int?,
        title: String?,
    ): ApiResponse<String> = withContext(dispatchersProvider.io) {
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

    suspend fun getNodes(): ApiResponse<List<NodeDto>> = withContext(dispatchersProvider.io) {
        client.get("/api/v1/nodes").body()
    }

    suspend fun getInvites(): ApiResponse<List<InviteDto>> = withContext(dispatchersProvider.io) {
        client.get("/api/v1/invites").body()
    }

    suspend fun getNode(id: String): ApiResponse<NodeDto?> = withContext(dispatchersProvider.io) {
        client.get("/api/v1/nodes/$id").body()
    }

    suspend fun deployNode(id: String): ApiResponse<ApplyResult?> = withContext(dispatchersProvider.io) {
        client.post("/api/v1/nodes/$id/deploy").body()
    }

    suspend fun deployAllNodes(userId: String? = null): DeployAllResponse? = withContext(dispatchersProvider.io) {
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
