package dev.meloda.shelt.web.admin.panel.settings

import dev.meloda.shelt.web.admin.panel.appDir
import dev.meloda.shelt.web.admin.panel.settings.model.AppSettings
import io.github.xxfast.kstore.KStore
import io.github.xxfast.kstore.file.storeOf
import kotlinx.io.files.Path

actual class SettingsStoreProvider actual constructor() {
    actual fun provideStore(): KStore<AppSettings> {
        return storeOf(file = Path("$appDir/app_settings.json"))
    }
}
