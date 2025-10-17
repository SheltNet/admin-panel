package dev.meloda.shelt.web.admin.panel.screens.users

import dev.meloda.shelt.web.admin.panel.model.entity.UserEntity

data class UsersScreenState(
    val isLoading: Boolean,
    val error: String?,
    val users: List<UserEntity>,
) {
    companion object {
        val EMPTY: UsersScreenState = UsersScreenState(
            isLoading = true,
            error = null,
            users = emptyList()
        )
    }
}
