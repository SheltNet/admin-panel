package dev.meloda.shelt.web.admin.panel.model.dto

import dev.meloda.shelt.web.admin.panel.common.Field
import dev.meloda.shelt.web.admin.panel.model.entity.UserStatus
import kotlin.reflect.KProperty1
import kotlin.reflect.full.declaredMemberProperties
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
) {

    fun anyUpdate(): Boolean {
        val props = this::class.declaredMemberProperties.any { property ->
            @Suppress("UNCHECKED_CAST")
            val kp1 = (property as? KProperty1<UserUpdateDto, Field<*>>)
            kp1?.get(this)?.exists() == true
        }

        return props
    }
}
