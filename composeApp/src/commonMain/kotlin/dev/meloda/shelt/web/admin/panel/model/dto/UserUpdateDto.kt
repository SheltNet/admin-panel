package dev.meloda.shelt.web.admin.panel.model.dto

import dev.meloda.shelt.web.admin.panel.common.Field
import dev.meloda.shelt.web.admin.panel.model.entity.UserStatus
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@OptIn(ExperimentalTime::class)
data class UserUpdateDto(
    val title: Field<String> = Field.Missing,
    val status: Field<UserStatus> = Field.Missing,
    val expiredAt: Field<Instant> = Field.Missing,
    val totalTraffic: Field<Long> = Field.Missing,
    val download: Field<Long> = Field.Missing,
    val upload: Field<Long> = Field.Missing,
    val paying: Field<Boolean> = Field.Missing,
    val hwIds: Field<String?> = Field.Missing
) {

    fun anyUpdate(): Boolean {
        return title.exists() || status.exists() || expiredAt.exists() ||
                totalTraffic.exists() || download.exists() || upload.exists() ||
                paying.exists() || hwIds.exists()
    }
}
