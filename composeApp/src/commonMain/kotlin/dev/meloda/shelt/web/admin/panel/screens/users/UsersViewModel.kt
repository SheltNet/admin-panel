package dev.meloda.shelt.web.admin.panel.screens.users

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.meloda.shelt.web.admin.panel.ext.setValue
import dev.meloda.shelt.web.admin.panel.model.dto.NodeDto
import dev.meloda.shelt.web.admin.panel.network.Api
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UsersViewModel(
    private val api: Api,
) : ViewModel() {

    private val _state = MutableStateFlow(UsersScreenState.EMPTY)
    val state = _state.asStateFlow()

    val usersNodesMap = mutableMapOf<String, List<String>>()

    val nodes = mutableListOf<NodeDto>()

    init {
        fetchData()
    }

    private fun fetchData() {
        viewModelScope.launch {
            var error: String? = null
            error = try {
                _state.setValue { old -> old.copy(isLoading = true) }

                val users = api.getUsersWithNodes().getOrThrow()
                    .map { dto ->
                        usersNodesMap[dto.user.id] = dto.nodeIds
                        dto.user.mapToEntity()
                    }
                    .sortedBy { it.title?.lowercase() }
                _state.setValue { old -> old.copy(users = users) }

                val nodes = api.getNodes(usersNodesMap.values.flatten().distinct())
                    .getOrThrow()

                with(this@UsersViewModel.nodes) {
                    clear()
                    addAll(nodes)
                }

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

    fun onRefreshButtonClicked() {
        fetchData()
    }

    fun onConsumeError() {
        _state.setValue { old -> old.copy(error = null) }
    }
}
