package dev.meloda.shelt.web.admin.panel.screens.users

import androidx.compose.ui.state.ToggleableState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.meloda.shelt.web.admin.panel.common.Field.Missing.asField
import dev.meloda.shelt.web.admin.panel.ext.setValue
import dev.meloda.shelt.web.admin.panel.model.EditKind
import dev.meloda.shelt.web.admin.panel.model.dto.NodeDto
import dev.meloda.shelt.web.admin.panel.model.dto.UserUpdateDto
import dev.meloda.shelt.web.admin.panel.model.entity.UserEntity
import dev.meloda.shelt.web.admin.panel.model.entity.UserStatus
import dev.meloda.shelt.web.admin.panel.network.Api
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.time.ExperimentalTime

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

                val nodes = api.getNodes().getOrThrow()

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

    fun onMultiSelectCheckboxCheckedChange(isChecked: Boolean) {
        _state.setValue { old ->
            old.copy(
                isMultiSelecting = isChecked,
                selectedUsers = if (!isChecked) emptyList() else old.selectedUsers
            )
        }
    }

    fun allSelectorCheckboxChecked(state: ToggleableState) {
        _state.setValue { old ->
            old.copy(
                selectedUsers = when (state) {
                    ToggleableState.On -> emptyList()
                    ToggleableState.Off, ToggleableState.Indeterminate -> {
                        old.users.map(UserEntity::id)
                    }
                }
            )
        }
    }

    fun onUserChecked(userId: String, isChecked: Boolean) {
        _state.setValue { old ->
            old.copy(
                selectedUsers = old.selectedUsers.let {
                    if (isChecked) {
                        if (!it.contains(userId)) it + userId
                        else it
                    } else {
                        if (it.contains(userId)) it - userId
                        else it
                    }
                }
            )
        }
    }

    fun onEditStateUpdated(editState: UserEditState) {
        _state.setValue { old -> old.copy(editState = editState) }
    }

    fun onEditNodesStateUpdated(editState: UsersEditNodesState) {
        _state.setValue { old -> old.copy(editNodesState = editState) }
    }

    fun onUserEditClicked(user: UserEntity) {
        _state.setValue { old ->
            old.copy(editState = UserEditState.forUser(user, usersNodesMap[user.id].orEmpty()))
        }
    }

    fun updateUserDialogCancelClick() {
        _state.setValue { old -> old.copy(editState = null) }
    }

    @OptIn(ExperimentalTime::class)
    suspend fun updateUserDialogConfirmClick(): Boolean {
        val editState = state.value.editState ?: return false
        val user = state.value.users.firstOrNull { it.id == editState.id } ?: return false

        val updateModel = UserUpdateDto(
            title = editState.title.asField(user.title),
            status = UserStatus.valueOf(editState.status).asField(user.status),
            expiredAt = editState.expiredAt.asField(user.expiredAt),
            totalTraffic = editState.total.asField(user.totalTraffic),
            download = editState.download.asField(user.download),
            upload = editState.upload.asField(user.upload),
            paying = editState.paying.asField(user.paying),
            hwIds =
                (if (editState.hwIds.isEmpty()) null
                else editState.hwIds.joinToString(",")).asField(user.hwIds)
        )

        return try {
            if (updateModel.anyUpdate()) {
                val success = api.updateUser(
                    id = user.id,
                    dto = updateModel
                ).getOrThrow()

                if (success) {
                    val index = state.value.users.indexOfFirst { it.id == user.id }
                    _state.setValue { old ->
                        old.copy(
                            users = old.users.toMutableList().also {
                                it[index] = user.copy(
                                    title = updateModel.title.value(user.title),
                                    status = updateModel.status.value(user.status)!!,
                                    expiredAt = updateModel.expiredAt.value(user.expiredAt),
                                    totalTraffic = updateModel.totalTraffic.value(user.totalTraffic),
                                    download = updateModel.download.value(user.download) ?: 0,
                                    upload = updateModel.upload.value(user.upload) ?: 0,
                                    paying = updateModel.paying.value(user.paying) == true,
                                    hwIds = updateModel.hwIds.value(user.hwIds)
                                )
                            }.toList()
                        )
                    }
                }
            }

            val oldUserNodeIds = usersNodesMap[user.id].orEmpty()
            if (oldUserNodeIds != editState.selectedNodes) {
                val response = api.setUserNodes(user.id, editState.selectedNodes).getOrThrow()
                usersNodesMap[user.id] = response.nodeIds
            }

            _state.setValue { old -> old.copy(editState = null) }

            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun onUpdateNodesDialogDismissed() {
        _state.setValue { old -> old.copy(editNodesState = null) }
    }

    fun onUpdateNodesDialogCancelClicked() {
        _state.setValue { old -> old.copy(editNodesState = null) }
    }

    suspend fun onUpdateNodesDialogConfirmClicked(): Boolean {
        val editState = state.value.editNodesState ?: return false

        val userIds = editState.userIds
        val nodeIds = editState.selectedNodes

        return try {
            when (editState.editKind) {
                EditKind.ADD -> api.addUsersNodes(userIds = userIds, nodeIds = nodeIds)
                EditKind.REMOVE -> api.removeUsersNodes(userIds = userIds, nodeIds = nodeIds)
                EditKind.REPLACE -> api.setUsersNodes(userIds = userIds, nodeIds = nodeIds)
            }.getOrThrow()

            // TODO: 06-Nov-25, Danil Nikolaev: do it without re-fetch
            fetchData()

            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
