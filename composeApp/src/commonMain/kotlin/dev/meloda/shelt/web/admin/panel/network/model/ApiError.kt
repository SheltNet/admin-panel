package dev.meloda.shelt.web.admin.panel.network.model

import kotlinx.serialization.Serializable

@Serializable
data class ApiError(
    val code: Int,
    val message: String
)
