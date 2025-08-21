package dev.meloda.shelt.web.admin.panel.settings.di

import dev.meloda.shelt.web.admin.panel.settings.SettingsController
import dev.meloda.shelt.web.admin.panel.settings.SettingsStoreProvider
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val settingsModule = module {
    single { SettingsStoreProvider().provideStore() }
    singleOf(::SettingsController)
}
