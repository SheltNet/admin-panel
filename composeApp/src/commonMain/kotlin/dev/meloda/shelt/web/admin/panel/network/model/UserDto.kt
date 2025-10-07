package dev.meloda.shelt.web.admin.panel.network.model

import kotlinx.serialization.Serializable

@Serializable
data class UserDto(
    val id: String,
    val telegramId: Long? = null,
    val title: String?,
    val status: String,
    val expiredAt: String? = null,
    val totalTraffic: Long? = null,
    val download: Long,
    val upload: Long,
)
