package dev.meloda.shelt.web.admin.panel.screens.users

import dev.meloda.shelt.web.admin.panel.model.entity.UserEntity
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@OptIn(ExperimentalTime::class)
data class UserEditState(
    val id: String,
    val title: String?,
    val status: String,
    val expiredAt: Instant?,
    val total: Long?,
    val upload: Long,
    val download: Long,
    val paying: Boolean,
    val selectedNodes: List<String>,
    val hwIds: List<String>,
) {
    companion object {
        fun forUser(user: UserEntity, selectedNodes: List<String>): UserEditState {
            return with(user) {
                UserEditState(
                    id = user.id,
                    title = title,
                    status = status.name,
                    expiredAt = expiredAt,
                    total = totalTraffic,
                    upload = upload,
                    download = download,
                    paying = paying,
                    selectedNodes = selectedNodes,
                    hwIds = hwIds.orEmpty().trim().ifEmpty { null }?.split(",")?.map(String::trim) ?: emptyList()
                )
            }
        }
    }
}
