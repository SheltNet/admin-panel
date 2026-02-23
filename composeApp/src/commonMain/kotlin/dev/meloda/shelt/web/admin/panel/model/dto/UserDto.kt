package dev.meloda.shelt.web.admin.panel.model.dto

import dev.meloda.shelt.web.admin.panel.model.entity.UserEntity
import dev.meloda.shelt.web.admin.panel.model.entity.UserStatus
import kotlinx.serialization.Serializable
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@Serializable
data class UserDto(
    val id: String,
    val telegramId: Long?,
    val title: String?,
    val status: String,
    val expiredAt: String?,
    val totalTraffic: Long?,
    val download: Long,
    val upload: Long,
    val paying: Boolean,
    val hwIds: String?,
) {
    @OptIn(ExperimentalTime::class)
    fun mapToEntity(): UserEntity = UserEntity(
        id = id,
        telegramId = telegramId,
        title = title,
        status = UserStatus.valueOf(status),
        expiredAt = expiredAt?.let(Instant::parse),
        totalTraffic = totalTraffic,
        download = download,
        upload = upload,
        paying = paying,
        hwIds = hwIds
    )
}

@Serializable
data class UserWithNodeIdsDto(
    val user: UserDto,
    val nodeIds: List<String>,
)
