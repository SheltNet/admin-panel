package dev.meloda.shelt.web.admin.panel.network.model

import kotlinx.serialization.Serializable

@Serializable
data class ApplyResult(
    val applied: Boolean,
    val sha: String,
    val prevSha: String?
)
