package dev.meloda.shelt.web.admin.panel.di

import dev.meloda.shelt.web.admin.panel.common.di.commonModule
import dev.meloda.shelt.web.admin.panel.network.di.networkModule
import dev.meloda.shelt.web.admin.panel.screens.nodes.nodesModule
import dev.meloda.shelt.web.admin.panel.screens.users.usersModule
import dev.meloda.shelt.web.admin.panel.settings.di.settingsModule
import org.koin.dsl.module

val appModule = module {
    includes(
        commonModule,
        settingsModule,
        networkModule,

        usersModule,
        nodesModule
    )
}
