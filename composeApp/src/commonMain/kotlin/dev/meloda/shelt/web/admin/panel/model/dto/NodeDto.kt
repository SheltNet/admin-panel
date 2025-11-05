package dev.meloda.shelt.web.admin.panel.model.dto

import kotlinx.serialization.Serializable

@Serializable
data class NodeDto(
    val id: String,
    val name: String,
    val url: String? = null,
    val status: String? = null,
    val updatedAt: String? = null,
    val location: String
)
