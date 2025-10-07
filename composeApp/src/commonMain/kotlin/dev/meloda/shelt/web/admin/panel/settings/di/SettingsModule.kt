package dev.meloda.shelt.web.admin.panel.settings.di

import dev.meloda.shelt.web.admin.panel.settings.SettingsController
import dev.meloda.shelt.web.admin.panel.settings.SettingsStoreProvider
import org.koin.core.module.dsl.singleOf
import org.koin.core.qualifier.named
import org.koin.dsl.module

const val KEY_APP_DIR = "APP_DIR"

val settingsModule = module {
    single<SettingsStoreProvider> {
        SettingsStoreProvider(appDir = get<String>(named(KEY_APP_DIR)))
    }
    singleOf(::SettingsController)
}
