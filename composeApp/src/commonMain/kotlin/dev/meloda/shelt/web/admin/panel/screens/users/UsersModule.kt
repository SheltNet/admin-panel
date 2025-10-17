package dev.meloda.shelt.web.admin.panel.screens.users

import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val usersModule = module {
    viewModelOf(::UsersViewModel)
}
