package dev.meloda.shelt.web.admin.panel.model

import kotlinx.serialization.Serializable

@Serializable
data class SetUsersNodesResponse(
    val userIds: List<String>,
    val nodeIds: List<String>,
)
