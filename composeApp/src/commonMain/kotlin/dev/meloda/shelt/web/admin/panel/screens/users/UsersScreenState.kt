package dev.meloda.shelt.web.admin.panel.screens.users

import androidx.compose.runtime.Immutable
import dev.meloda.shelt.web.admin.panel.model.entity.UserEntity

@Immutable
data class UsersScreenState(
    val isLoading: Boolean,
    val error: String?,
    val users: List<UserEntity>,
    val isMultiSelecting: Boolean,
    val selectedUsers: List<String>,
    val editState: UserEditState?,
    val editNodesState: UsersEditNodesState?,
) {
    companion object {
        val EMPTY: UsersScreenState = UsersScreenState(
            isLoading = true,
            error = null,
            users = emptyList(),
            isMultiSelecting = false,
            selectedUsers = emptyList(),
            editState = null,
            editNodesState = null
        )
    }
}
