package dev.meloda.shelt.web.admin.panel.settings

import dev.meloda.shelt.web.admin.panel.settings.model.AppSettings
import io.github.xxfast.kstore.KStore
import io.github.xxfast.kstore.storage.storeOf

actual class SettingsStoreProvider actual constructor(appDir: String) {
    actual fun provideStore(): KStore<AppSettings> = storeOf(key = "app_settings")
}
