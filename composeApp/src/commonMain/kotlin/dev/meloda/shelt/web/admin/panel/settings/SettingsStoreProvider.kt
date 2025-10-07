package dev.meloda.shelt.web.admin.panel.settings

import dev.meloda.shelt.web.admin.panel.settings.model.AppSettings
import io.github.xxfast.kstore.KStore

expect class SettingsStoreProvider(appDir: String) {
    fun provideStore(): KStore<AppSettings>
}
