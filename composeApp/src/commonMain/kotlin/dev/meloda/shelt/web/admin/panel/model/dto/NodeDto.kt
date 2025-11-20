package dev.meloda.shelt.web.admin.panel.model.dto

import kotlinx.serialization.Serializable

@Serializable
data class NodeDto(
    val id: String,
    val name: String,
    val innerName: String,
    val description: String?,
    val ip: String,
    val apiUrl: String,
    val apiPort: Int,
    val port: Int,
    val url: String,
    val location: String,
    val status: String,
    val createdAt: String,
    val updatedAt: String?,
    val realityDest: String,
    val realityServerNames: String,
    val realityPrivateKey: String,
    val realityPublicKey: String,
    val realityShortIds: String,
    val flow: String,
    val download: Long,
    val upload: Long,
)
