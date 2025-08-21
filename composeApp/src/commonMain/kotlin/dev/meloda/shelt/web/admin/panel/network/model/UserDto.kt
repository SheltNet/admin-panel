package dev.meloda.shelt.web.admin.panel.network.model

import kotlinx.serialization.Serializable

@Serializable
data class UserDto(
    val id: String,
    val telegramId: Long? = null,
    val state: Int,
    val expiresAt: String? = null,
    val totalGB: Long? = null,
)
