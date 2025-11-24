package dev.meloda.shelt.web.admin.panel.screens.nodes

import androidx.compose.ui.state.ToggleableState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.meloda.shelt.web.admin.panel.common.Field.Missing.asField
import dev.meloda.shelt.web.admin.panel.ext.setValue
import dev.meloda.shelt.web.admin.panel.model.NodeLocation
import dev.meloda.shelt.web.admin.panel.model.dto.NodeDto
import dev.meloda.shelt.web.admin.panel.model.dto.NodeUpdateDto
import dev.meloda.shelt.web.admin.panel.model.entity.NodeStatus
import dev.meloda.shelt.web.admin.panel.network.Api
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

class NodesViewModel(
    private val api: Api,
) : ViewModel() {

    private val _state = MutableStateFlow(NodesScreenState.EMPTY)
    val state = _state.asStateFlow()

    init {
        fetchData()
    }

    private fun fetchData() {
        viewModelScope.launch {
            var error: String? = null
            error = try {
                _state.setValue { old -> old.copy(isLoading = true) }

                val nodes = api.getNodes().getOrThrow()
                    .sortedBy(NodeDto::innerName)

                _state.setValue { old -> old.copy(nodes = nodes) }
                null
            } catch (e: Exception) {
                e.printStackTrace()

                val errorMessage = e.message
                errorMessage
            } finally {
                _state.setValue { old -> old.copy(isLoading = false, error = error) }
            }
        }
    }

    fun onDeployAllButtonClicked() {
        viewModelScope.launch {
            _state.setValue { old ->
                old.copy(deployingNodes = state.value.nodes.map(NodeDto::id).toSet())
            }

            var error: String? = null
            error = try {
                val result = api.deployAllNodes()!!
                println("DEPLOY_ALL_RESULT: $result")

                val newNodes = state.value.nodes.map { node ->
                    node.copy(
                        status = when {
                            result.failed.any { it.nodeId == node.id } -> NodeStatus.ERROR
                            result.success.any { it.nodeId == node.id } -> NodeStatus.ACTIVE
                            else -> NodeStatus.UNKNOWN
                        }.name
                    )
                }

                _state.setValue { old -> old.copy(nodes = newNodes) }
                null
            } catch (e: Exception) {
                e.printStackTrace()
                val errorMessage = e.message
                errorMessage
            } finally {
                _state.setValue { old ->
                    old.copy(
                        isLoading = false,
                        deployingNodes = emptySet(),
                        error = error
                    )
                }
            }
        }
    }

    @OptIn(ExperimentalTime::class)
    fun onDeployNodeButtonClicked(nodeId: String) {
        viewModelScope.launch {
            var error: String? = null
            error = try {
                _state.setValue { old ->
                    old.copy(
                        deployingNodes = old.deployingNodes.toMutableSet().also { it.add(nodeId) }.toSet()
                    )
                }

                val result = api.deployNode(nodeId).getOrNull()
                val newNodes: List<NodeDto> = if (result != null && (result.applied || result.sha == result.prevSha)) {
                    val updatedNode = api.getNode(nodeId).getOrNull()
                    state.value.nodes.map { node ->
                        if (node.id == nodeId) {
                            updatedNode ?: node.copy(
                                status = NodeStatus.ACTIVE.name,
                                updatedAt = Clock.System.now().toString()
                            )
                        } else node
                    }

                } else {
                    error = "Failed to deploy node"
                    state.value.nodes.map { node ->
                        if (node.id == nodeId) {
                            node.copy(status = NodeStatus.ERROR.name)
                        } else node
                    }
                }

                _state.setValue { old -> old.copy(nodes = newNodes) }
                null
            } catch (e: Exception) {
                e.printStackTrace()
                val errorMessage = e.message
                errorMessage
            } finally {
                _state.setValue { old ->
                    old.copy(
                        isLoading = false,
                        deployingNodes = old.deployingNodes.toMutableSet().also { it.remove(nodeId) }.toSet(),
                        error = error
                    )
                }
            }
        }
    }

    fun onRefreshButtonClicked() {
        fetchData()
    }

    fun onToggleHostsVisibilityButtonClicked() {
        _state.setValue { old -> old.copy(showHosts = !old.showHosts) }
    }

    fun onConsumeError() {
        _state.setValue { old -> old.copy(error = null) }
    }

    fun onMultiSelectCheckboxCheckedChange(isChecked: Boolean) {
        _state.setValue { old ->
            old.copy(
                isMultiSelecting = isChecked,
                selectedNodes = if (!isChecked) emptyList() else old.selectedNodes
            )
        }
    }

    fun allSelectorCheckboxChanged(state: ToggleableState) {
        _state.setValue { old ->
            old.copy(
                selectedNodes = when (state) {
                    ToggleableState.On -> emptyList()
                    ToggleableState.Off, ToggleableState.Indeterminate -> {
                        old.nodes.map(NodeDto::id)
                    }
                }
            )
        }
    }

    fun onNodeChecked(nodeId: String, isChecked: Boolean) {
        _state.setValue { old ->
            old.copy(
                selectedNodes = old.selectedNodes.let {
                    if (isChecked) {
                        if (!it.contains(nodeId)) it + nodeId
                        else it
                    } else {
                        if (it.contains(nodeId)) it - nodeId
                        else it
                    }
                }
            )
        }
    }

    fun onEditStateUpdated(editState: NodeEditState) {
        _state.setValue { old -> old.copy(editState = editState) }
    }

    fun onNodeEditClicked(node: NodeDto) {
        _state.setValue { old ->
            old.copy(editState = NodeEditState.forNode(node))
        }
    }

    fun updateNodeDialogCancelClick() {
        _state.setValue { old -> old.copy(editState = null) }
    }

    suspend fun updateNodeDialogConfirmClicked(): Boolean {
        val editState = state.value.editState ?: return false
        val node = state.value.nodes.firstOrNull { it.id == editState.id } ?: return false

        val updateModel = NodeUpdateDto(
            name = editState.name.trim().asField(node.name),
            innerName = editState.innerName.trim().asField(node.innerName),
            description = editState.description.orEmpty().trim().ifEmpty { null }.asField(node.description),
            ip = editState.ip.asField(node.ip),
            apiUrl = editState.apiUrl.asField(node.apiUrl),
            apiPort = editState.apiPort.asField(node.apiPort),
            port = editState.port.asField(node.port),
            url = editState.url.asField(node.url),
            location = editState.location.asField(node.location.let(NodeLocation::valueOf)),
            status = editState.status.asField(node.status.let(NodeStatus::valueOf))
        )

        return try {
            if (updateModel.anyUpdate()) {
                val success = api.updateNode(
                    id = node.id,
                    dto = updateModel
                ).getOrThrow()

                if (success) {
                    val index = state.value.nodes.indexOfFirst { it.id == node.id }
                    _state.setValue { old ->
                        old.copy(
                            nodes = old.nodes.toMutableList().also {
                                it[index] = node.copy(
                                    name = updateModel.name.value(node.name)!!,
                                    innerName = updateModel.innerName.value(node.innerName)!!,
                                    description = updateModel.description.value(node.description),
                                    ip = updateModel.ip.value(node.ip)!!,
                                    apiUrl = updateModel.apiUrl.value(node.apiUrl)!!,
                                    apiPort = updateModel.apiPort.value(node.apiPort)!!,
                                    port = updateModel.port.value(node.port)!!,
                                    url = updateModel.url.value(node.url)!!,
                                    location = updateModel.location.value(node.location.let(NodeLocation::valueOf))!!.name,
                                    status = updateModel.status.value(node.status.let(NodeStatus::valueOf))!!.name
                                )
                            }.toList()
                        )
                    }
                }
            }

            _state.setValue { old -> old.copy(editState = null) }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
