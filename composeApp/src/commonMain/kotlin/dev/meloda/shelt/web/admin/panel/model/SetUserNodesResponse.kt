package dev.meloda.shelt.web.admin.panel.model

import kotlinx.serialization.Serializable

@Serializable
data class SetUserNodesResponse(
    val userId: String,
    val nodeIds: List<String>,
)
