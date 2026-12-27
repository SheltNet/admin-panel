package dev.meloda.shelt.web.admin.panel.model

import kotlinx.serialization.Serializable

@Serializable
data class ApiError(
    val code: Int,
    val message: String
)
