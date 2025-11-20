package dev.meloda.shelt.web.admin.panel.model.dto

import dev.meloda.shelt.web.admin.panel.common.Field
import dev.meloda.shelt.web.admin.panel.model.NodeLocation
import dev.meloda.shelt.web.admin.panel.model.entity.NodeStatus

data class NodeUpdateDto(
    val name: Field<String> = Field.Missing,
    val innerName: Field<String> = Field.Missing,
    val description: Field<String?> = Field.Missing,
    val ip: Field<String> = Field.Missing,
    val apiUrl: Field<String> = Field.Missing,
    val apiPort: Field<Int> = Field.Missing,
    val port: Field<Int> = Field.Missing,
    val url: Field<String> = Field.Missing,
    val location: Field<NodeLocation> = Field.Missing,
    val status: Field<NodeStatus> = Field.Missing,
) {
    fun anyUpdate(): Boolean {
        return name.exists() || innerName.exists() || description.exists() ||
                ip.exists() || apiUrl.exists() || apiPort.exists() || port.exists() ||
                url.exists() || location.exists() || status.exists()
    }
}
