package dev.meloda.shelt.web.admin.panel.model.entity

import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@OptIn(ExperimentalTime::class)
data class UserEntity(
    val id: String,
    val telegramId: Long?,
    val title: String?,
    val status: UserStatus,
    val expiredAt: Instant?,
    val totalTraffic: Long?,
    val download: Long,
    val upload: Long,
    val paying: Boolean
)
