package dev.meloda.shelt.web.admin.panel.network.model

import kotlinx.serialization.Serializable

@Serializable
data class InviteDto(
    val id: String,
    val tokenSha256: String,
    val usedAt: String?,
    val createdAt: String,
    val updatedAt: String?,
    val expiredAt: String,
    val attempts: Int,
    val totalTraffic: Long?,
    val configDurationDays: Int?,
    val title: String?,
)
