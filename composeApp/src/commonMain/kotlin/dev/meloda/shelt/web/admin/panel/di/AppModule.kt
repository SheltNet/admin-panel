package dev.meloda.shelt.web.admin.panel.di

import dev.meloda.shelt.web.admin.panel.network.di.networkModule
import dev.meloda.shelt.web.admin.panel.settings.di.settingsModule
import org.koin.dsl.module

val appModule = module {
    includes(
        settingsModule,
        networkModule,
    )
}
