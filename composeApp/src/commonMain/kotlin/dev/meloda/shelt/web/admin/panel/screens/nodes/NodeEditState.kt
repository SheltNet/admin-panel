package dev.meloda.shelt.web.admin.panel.screens.nodes

import dev.meloda.shelt.web.admin.panel.model.NodeLocation
import dev.meloda.shelt.web.admin.panel.model.dto.NodeDto
import dev.meloda.shelt.web.admin.panel.model.entity.NodeStatus
import kotlinx.serialization.Serializable

@Serializable
data class NodeEditState(
    val id: String,
    val name: String,
    val innerName: String,
    val description: String?,
    val ip: String,
    val apiUrl: String,
    val apiPort: Int,
    val port: Int,
    val url: String,
    val status: NodeStatus,
    val location: NodeLocation,
) {
    companion object {
        fun forNode(node: NodeDto): NodeEditState {
            return with(node) {
                NodeEditState(
                    id = id,
                    name = name,
                    innerName = innerName,
                    description = description,
                    ip = ip,
                    apiUrl = apiUrl,
                    apiPort = apiPort,
                    port = port,
                    url = url,
                    status = status.let(NodeStatus::valueOf),
                    location = location.let(NodeLocation::valueOf),
                )
            }
        }
    }
}
