package dev.meloda.shelt.web.admin.panel.screens.users

import dev.meloda.shelt.web.admin.panel.model.EditKind

data class UsersEditNodesState(
    val userIds: List<String>,
    val selectedNodes: List<String>,
    val editKind: EditKind,
)
