package dev.meloda.shelt.web.admin.panel.screens.nodes

import dev.meloda.shelt.web.admin.panel.model.dto.NodeDto

data class NodesScreenState(
    val isLoading: Boolean,
    val error: String?,
    val showHosts: Boolean,
    val nodes: List<NodeDto>,
    val deployingNodes: Set<String>,
    val isMultiSelecting: Boolean,
    val selectedNodes: List<String>,
    val editState: NodeEditState?,
) {
    companion object {
        val EMPTY: NodesScreenState = NodesScreenState(
            isLoading = true,
            error = null,
            showHosts = false,
            nodes = emptyList(),
            deployingNodes = emptySet(),
            isMultiSelecting = false,
            selectedNodes = emptyList(),
            editState = null
        )
    }
}
